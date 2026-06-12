package com.wcstats.core.config;

import com.wcstats.core.messaging.SyncTaskMessage;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.ssl.truststore.location:}")
    private String caPemLocation;

    @Value("${spring.kafka.ssl.keystore.location:}")
    private String svcPemLocation;

    private String resolvePemLocation(String location) throws IOException {
        if (location.startsWith("classpath:")) {
            String resource = location.substring("classpath:".length());
            Path tempFile = Files.createTempFile("pem-", ".pem");
            new ClassPathResource(resource).getInputStream().transferTo(Files.newOutputStream(tempFile));
            tempFile.toFile().deleteOnExit();
            return tempFile.toString();
        }
        Path path = Path.of(location);
        if (!path.isAbsolute()) {
            path = Path.of(System.getProperty("user.dir"), location).toAbsolutePath();
        }
        return path.toString();
    }

    public Map<String, Object> producerProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put("auto.register.schemas", "false");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        if (!caPemLocation.isBlank() && !svcPemLocation.isBlank()) {
            try {
                props.put("security.protocol", "SSL");
                props.put("ssl.truststore.location", resolvePemLocation(caPemLocation));
                props.put("ssl.truststore.type", "PEM");
                props.put("ssl.keystore.location", resolvePemLocation(svcPemLocation));
                props.put("ssl.keystore.type", "PEM");
            } catch (IOException e) {
                throw new RuntimeException("Failed to resolve PEM files", e);
            }
        }

        return props;
    }

    @Bean
    public ProducerFactory<String, SyncTaskMessage> producerFactory() {
        return new DefaultKafkaProducerFactory<>(producerProps());
    }

    @Bean
    public KafkaTemplate<String, SyncTaskMessage> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
