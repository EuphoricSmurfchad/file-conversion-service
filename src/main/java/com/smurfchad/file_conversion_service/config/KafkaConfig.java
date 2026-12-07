package com.smurfchad.file_conversion_service.config;

import org.apache.kafka.clients.admin.NewTopic;

import org.apache.kafka.common.config.TopicConfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic fileConversionRequestTopic() {
        return TopicBuilder.name("file-conversion-request")
                .partitions(3)
                .replicas(3)
                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                .config(TopicConfig.RETENTION_BYTES_CONFIG, "524288000")
                .build();
    }

    // @Bean
    // public NewTopic fileConversionResponseTopic() {
    //     return TopicBuilder.name("file-conversion-response")
    //             .partitions(3)
    //             .replicas(3)
    //             .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
    //             .config(TopicConfig.RETENTION_BYTES_CONFIG, "524288000")
    //             .build();
    // }

}
