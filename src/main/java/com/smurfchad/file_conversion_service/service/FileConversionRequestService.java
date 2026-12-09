package com.smurfchad.file_conversion_service.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;

import com.smurfchad.file_conversion_service.db.entity.InboxEvent;
import com.smurfchad.file_conversion_service.db.repository.InboxEventRepository;
import com.smurfchad.file_conversion_service.service.converter.Converter;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileConversionRequestService {

    private final InboxEventRepository inboxEventRepository;
    private final MinioClient minioClient;
    private final List<Converter> converters;
    private final Tika tika = new Tika();
    private final FileConversionRequestService fileConversionRequestService;

    public Optional<String> convert(UUID eventId, String url) {

        if (inboxEventRepository.existsByEventId(eventId)) {
            return Optional.empty();
        }

        URI uri = URI.create(url);
        String path = uri.getPath().replaceFirst("^/", "");
        String[] parts = path.split("/");
        if (parts.length < 3 ) {
            throw new IllegalArgumentException("Неправильная ссылка");
        }
        String bucket = parts[1];
        String fileName = parts[2];
        String newFileName = fileName.replaceFirst("\\.[^.]+$", "") + ".pdf";
        byte[] fileBytes;
        try (InputStream minioStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(fileName)
                        .build()

        )) {
            fileBytes = minioStream.readAllBytes();
        } catch (IOException | InvalidKeyException | ErrorResponseException | InsufficientDataException
                | InternalException | InvalidResponseException | NoSuchAlgorithmException | ServerException
                | XmlParserException | IllegalArgumentException e) {
            log.error("Не удалось прочитать файл", e);
            throw new RuntimeException(e);
        }
        String contentType = tika.detect(fileBytes, fileName);
        byte[] fileBytesPDF;
        Converter converter = converters.stream()
                .filter(x -> x.supports(contentType))
                .findFirst()
                .orElseThrow(() -> new UnsupportedOperationException("Данный тип файла не поддерживается"));
        try {
            fileBytesPDF = converter.convert(fileBytes);
        } catch (Exception e) {
            log.error("Не удалось конвертировать в PDF", e);
            throw new RuntimeException(e);
        }
        try {
            fileConversionRequestService.putBytesAndWriteInbox(eventId, url, fileBytesPDF, bucket, newFileName);
        } catch (Exception e) {
            log.error("Не удалось сохранить файл", e);
            try {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucket)
                                .object(fileName)
                                .build());
            } catch (InvalidKeyException | ErrorResponseException | InsufficientDataException | InternalException
                    | InvalidResponseException | NoSuchAlgorithmException | ServerException | XmlParserException
                    | IllegalArgumentException | IOException e1) {
                log.error("Не удалось удалить файл", e1);
            }
            throw new RuntimeException(e);
        }

        return Optional.of(url.replaceFirst("\\.[^./]+$", "") + ".pdf");
    }

    @Transactional
    public void putBytesAndWriteInbox(UUID eventId, String url, byte[] fileBytesPDF, String bucket,
            String newFileName) throws Exception {
        putBytes(fileBytesPDF, bucket, newFileName);
        InboxEvent inboxEvent = new InboxEvent();
        inboxEvent.setEventId(eventId);
        inboxEvent.setUrl(url);
        inboxEvent.setCreatedAt(LocalDateTime.now());
        inboxEventRepository.save(inboxEvent);
        log.info("Event {} in inbox table", eventId);

    }

    private void putBytes(byte[] fileBytesPDF, String bucket, String newFileName) throws Exception {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(fileBytesPDF)) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(newFileName)
                            .stream(inputStream, fileBytesPDF.length, -1)
                            .contentType("application/pdf")
                            .build());
        }
    }

}
