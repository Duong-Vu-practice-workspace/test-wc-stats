package com.wcstats.core.dto.tltable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TlTeamRowXg {

    private String name;

    @JsonProperty("shortName")
    private String shortName;

    @JsonProperty("id")
    private Long id;

    @JsonProperty("pageUrl")
    private String pageUrl;

    private Object ongoing;
    private Integer played;
    private Integer wins;
    private Integer draws;
    private Integer losses;

    @JsonProperty("scoresStr")
    private String scoresStr;

    @JsonProperty("goalConDiff")
    private Integer goalConDiff;

    private Integer pts;

    @JsonProperty("teamId")
    private Integer teamId;

    @JsonProperty("teamName")
    private String teamName;

    private Double xg;
    private Double xgConceded;
    private Double xPoints;
    private Integer position;
    private Double xgDiff;
    private Double xgConcededDiff;
    private Double xPointsDiff;
    private Integer xPosition;

    @JsonProperty("idx")
    private Integer idx;

    private Integer xPositionDiff;
    private String qualColor;
}
