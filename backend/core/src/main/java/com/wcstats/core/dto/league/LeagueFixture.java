package com.wcstats.core.dto.league;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LeagueFixture {

    @JsonProperty("id")
    private String id;

    private LeagueTeam home;
    private LeagueTeam away;

    private String group;
    private String round;

    @JsonProperty("roundName")
    private Object roundName;

    private String pageUrl;
    private MatchStatus status;
}
