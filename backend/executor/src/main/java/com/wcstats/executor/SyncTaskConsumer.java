package com.wcstats.executor;

import com.wcstats.core.messaging.SyncTaskMessage;
import com.wcstats.core.service.FotMobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SyncTaskConsumer {

    private final FotMobService fotMobService;

    @KafkaListener(
            topics = "${kafka.topics.sync-tasks:wc-stats-sync-tasks}",
            groupId = "${kafka.group-id:wc-stats-executor}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleSyncTask(SyncTaskMessage message) {
        log.info("Received sync task: {}", message.getTaskType());
        try {
            switch (message.getTaskType()) {
                case STANDINGS -> fotMobService.fetchAndSaveStandings();
                case MATCHES -> fotMobService.fetchAndSaveMatches();
                case MATCH_DETAIL -> {
                    if (message.getMatchId() != null) {
                        fotMobService.fetchAndSaveMatchDetails(message.getMatchId());
                    }
                }
                case ALL_MATCH_DETAILS -> fotMobService.fetchAllFinishedMatchDetails();
                case SEASON_PLAYER_STATS -> {
                    if (message.getStatName() != null) {
                        fotMobService.fetchAndSaveSeasonPlayerStats(message.getStatName());
                    } else {
                        fotMobService.fetchAllSeasonPlayerStats();
                    }
                }
                case SEASON_TEAM_STATS -> {
                    if (message.getStatName() != null) {
                        fotMobService.fetchAndSaveSeasonTeamStats(message.getStatName());
                    } else {
                        fotMobService.fetchAllSeasonTeamStats();
                    }
                }
                case FULL_SYNC -> fotMobService.fullSync();
            }
            log.info("Sync task completed: {}", message.getTaskType());
        } catch (Exception e) {
            log.error("Sync task failed: {} - {}", message.getTaskType(), e.getMessage(), e);
        }
    }
}
