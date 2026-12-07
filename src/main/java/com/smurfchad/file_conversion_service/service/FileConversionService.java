package com.smurfchad.file_conversion_service.service;

import java.io.ByteArrayInputStream;

import java.io.InputStream;
import java.net.URI;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.smurfchad.file_conversion_service.db.entity.InboxEvent;
import com.smurfchad.file_conversion_service.db.repository.InboxEventRepository;
import com.smurfchad.file_conversion_service.service.converter.Converter;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileConversionService {

    private final InboxEventRepository inboxEventRepository;
    private final MinioClient minioClient;
    private final Converter converter;

    @Transactional
    public void convert(UUID id, String url) {
        if (inboxEventRepository.existsById(id)) {
            log.info("event {} is already done", id);
            return;
        }

        URI uri = URI.create(url);
        String path = uri.getPath().replaceFirst("^/", "");
        String[] parts = path.split("/");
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
        } catch (Exception e) {
            throw new RuntimeException();
        }
        byte[] fileBytesPDF;
        try {
            fileBytesPDF = converter.convert(fileBytes);
        } catch (Exception e) {
            throw new RuntimeException();
        }
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(fileBytesPDF)) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(newFileName)
                            .stream(inputStream, fileBytesPDF.length, -1)
                            .contentType("application/pdf")
                            .build());
        } catch (Exception e) {
            throw new RuntimeException();
        }
        
        InboxEvent inboxEvent = new InboxEvent();
        inboxEvent.setId(id);
        inboxEvent.setPath(url);
        inboxEventRepository.save(inboxEvent);
    }

}
