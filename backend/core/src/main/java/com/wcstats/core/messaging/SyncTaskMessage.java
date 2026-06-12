package com.wcstats.core.messaging;

import lombok.Data;

@Data
public class SyncTaskMessage {

    public enum TaskType {
        STANDINGS,
        MATCHES,
        MATCH_DETAIL,
        ALL_MATCH_DETAILS,
        SEASON_PLAYER_STATS,
        SEASON_TEAM_STATS,
        FULL_SYNC
    }

    private TaskType taskType;
    private Long matchId;
    private String statName;

    public static SyncTaskMessage of(TaskType taskType) {
        SyncTaskMessage msg = new SyncTaskMessage();
        msg.setTaskType(taskType);
        return msg;
    }

    public static SyncTaskMessage matchDetail(Long matchId) {
        SyncTaskMessage msg = new SyncTaskMessage();
        msg.setTaskType(TaskType.MATCH_DETAIL);
        msg.setMatchId(matchId);
        return msg;
    }

    public static SyncTaskMessage seasonStat(TaskType taskType, String statName) {
        SyncTaskMessage msg = new SyncTaskMessage();
        msg.setTaskType(taskType);
        msg.setStatName(statName);
        return msg;
    }
}
