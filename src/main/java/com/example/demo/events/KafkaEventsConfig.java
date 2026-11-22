package com.example.demo.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration(proxyBeanMethods = false)
public class KafkaEventsConfig {
    @Bean
    NewTopic todoCreatedTopic() {
        return TopicBuilder
                .name(TodoEventsProducer.TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic todoCreatedDeadLetterTopic() {
        return TopicBuilder
                .name(TodoEventsProducer.TOPIC + ".DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    DefaultErrorHandler errorHandler(
            KafkaTemplate<String, TodoCreated> kafkaTemplate
    ) {
        var recoverer =
                new DeadLetterPublishingRecoverer(kafkaTemplate);

        return new DefaultErrorHandler(
                recoverer,
                new FixedBackOff(1000L, 2L)
        );
    }
}