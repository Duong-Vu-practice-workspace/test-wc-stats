package com.wcstats.core.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SyncTaskProducer {

    private final KafkaTemplate<String, SyncTaskMessage> kafkaTemplate;

    public void sendTask(SyncTaskMessage message) {
        log.info("Sending sync task: {}", message.getTaskType());
        kafkaTemplate.send("wc-stats-sync-tasks", message.getTaskType().name(), message);
    }
}
