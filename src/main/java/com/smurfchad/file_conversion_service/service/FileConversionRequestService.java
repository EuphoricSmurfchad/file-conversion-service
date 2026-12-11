package com.smurfchad.file_conversion_service.service;

import java.io.ByteArrayInputStream;

import java.io.InputStream;
import java.net.URI;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.tika.Tika;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.smurfchad.file_conversion_service.db.entity.InboxEvent;
import com.smurfchad.file_conversion_service.db.repository.InboxEventRepository;
import com.smurfchad.file_conversion_service.exception.StorageException;
import com.smurfchad.file_conversion_service.service.converter.Converter;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveBucketArgs;
import io.minio.RemoveObjectArgs;

import jakarta.transaction.Transactional;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FileConversionRequestService {

    private final InboxEventRepository inboxEventRepository;
    private final MinioClient minioClient;
    private final List<Converter> converters;
    private final Tika tika = new Tika();
    private final FileConversionRequestService fileConversionRequestService;

    public FileConversionRequestService(
            InboxEventRepository inboxEventRepository,
            MinioClient minioClient,
            List<Converter> converters,
            @Lazy FileConversionRequestService fileConversionRequestService) {
        this.inboxEventRepository = inboxEventRepository;
        this.minioClient = minioClient;
        this.converters = converters;
        this.fileConversionRequestService = fileConversionRequestService;
    }

    public Optional<String> convert(UUID eventId, String url) {

        if (inboxEventRepository.existsByEventId(eventId)) {
            return Optional.empty();
        }

        URI uri = URI.create(url);
        String path = uri.getPath().replaceFirst("^/", "");
        String[] parts = path.split("/");
        String bucket = parts[0];
        String fileName = parts[1];
        String newFileName = fileName.replaceFirst("\\.[^.]+$", "") + ".pdf";
        byte[] fileBytes;
        try (InputStream minioStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(fileName)
                        .build()

        )) {
            fileBytes = minioStream.readAllBytes();
        } catch (Exception e) {
            log.error("Не удалось прочитать файл", e);
            try {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucket)
                                .object(newFileName)
                                .build());
                minioClient.removeBucket(
                        RemoveBucketArgs.builder()
                                .bucket(bucket)
                                .build());
            } catch (Exception e1) {
                log.error("Не удалось удалить файл", e1);
            }
            throw new StorageException(e);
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
            try {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucket)
                                .object(newFileName)
                                .build());
                minioClient.removeBucket(
                        RemoveBucketArgs.builder()
                                .bucket(bucket)
                                .build());
            } catch (Exception e1) {
                log.error("Не удалось удалить файл", e1);
            }
            throw new StorageException(e);
        }
        try {
            fileConversionRequestService.putBytesAndWriteInbox(eventId, url, fileBytesPDF, bucket, newFileName);
        } catch (Exception e) {
            log.error("Не удалось сохранить файл", e);
            try {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucket)
                                .object(newFileName)
                                .build());
                minioClient.removeBucket(
                        RemoveBucketArgs.builder()
                                .bucket(bucket)
                                .build());
            } catch (Exception e1) {
                log.error("Не удалось удалить файл", e1);
            }
            throw new StorageException(e);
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
