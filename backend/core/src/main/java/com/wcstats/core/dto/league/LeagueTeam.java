package com.wcstats.core.dto.league;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LeagueTeam {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("longName")
    private String longName;

    @JsonProperty("shortName")
    private String shortName;

    @JsonProperty("score")
    private Integer score;
}
