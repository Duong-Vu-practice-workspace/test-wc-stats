package com.wcstats.core.dto.tltable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TlTeamRow {

    private String name;

    @JsonProperty("shortName")
    private String shortName;

    @JsonProperty("id")
    private Long id;

    @JsonProperty("pageUrl")
    private String pageUrl;

    private Integer deduction;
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
    private Integer idx;
    private String qualColor;

    @JsonProperty("goalsScored")
    private Integer goalsScored;
}
