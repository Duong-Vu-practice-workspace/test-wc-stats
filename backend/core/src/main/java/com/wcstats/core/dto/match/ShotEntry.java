package com.wcstats.core.dto.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShotEntry {

    @JsonProperty("id")
    private Long id;

    private String eventType;

    @JsonProperty("teamId")
    private Integer teamId;

    @JsonProperty("playerId")
    private Integer playerId;

    @JsonProperty("playerName")
    private String playerName;

    private Double x;
    private Double y;

    @JsonProperty("min")
    private Integer min;

    @JsonProperty("minAdded")
    private Integer minAdded;

    private Boolean isBlocked;
    private Boolean isOnTarget;
    private Double blockedX;
    private Double blockedY;
    private Double goalCrossedY;
    private Double goalCrossedZ;

    @JsonProperty("expectedGoals")
    private Double expectedGoals;

    @JsonProperty("expectedGoalsOnTarget")
    private Double expectedGoalsOnTarget;

    private String shotType;
    private String situation;
    private String period;
    private Boolean isOwnGoal;
    private Boolean isSavedOffLine;
    private Boolean isFromInsideBox;
    private Long keeperId;
    private String teamColor;
    private String firstName;
    private String lastName;
    private String fullName;
    private Object onGoalShot;
}
