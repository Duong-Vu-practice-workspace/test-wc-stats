package com.wcstats.executor.config;

import com.wcstats.core.messaging.SyncTaskMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    private final Map<String, Object> baseProps;

    public KafkaConsumerConfig(com.wcstats.core.config.KafkaProducerConfig producerConfig,
                               @Value("${kafka.group-id}") String groupId) {
        this.baseProps = producerConfig.producerProps();
        this.baseProps.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        this.baseProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        this.baseProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        this.baseProps.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
        this.baseProps.put(JsonDeserializer.TRUSTED_PACKAGES, "com.wcstats.core.messaging");
        this.baseProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE, SyncTaskMessage.class.getName());
        this.baseProps.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 600000);
    }

    @Bean
    public ConsumerFactory<String, SyncTaskMessage> consumerFactory() {
        return new DefaultKafkaConsumerFactory<>(baseProps);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, SyncTaskMessage> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, SyncTaskMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }
}
