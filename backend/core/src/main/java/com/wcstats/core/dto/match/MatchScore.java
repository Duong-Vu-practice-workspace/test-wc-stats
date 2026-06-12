package com.wcstats.core.dto.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchScore {

    @JsonProperty("homeTeam")
    private ScoreTeam homeTeam;

    @JsonProperty("awayTeam")
    private ScoreTeam awayTeam;
}
