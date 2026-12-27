package com.wipro.talentnext.studentservice.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declares the student-events topic. Spring Kafka creates it on
 * startup if it does not exist yet. One partition and one replica
 * are enough for a local single-broker setup.
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic studentEventsTopic() {
        return TopicBuilder.name(StudentEventProducer.TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
