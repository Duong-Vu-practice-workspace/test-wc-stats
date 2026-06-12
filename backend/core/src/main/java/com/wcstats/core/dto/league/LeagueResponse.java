package com.wcstats.core.dto.league;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LeagueResponse {

    private LeagueDetails details;
    private LeagueFixtures fixtures;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LeagueDetails {
        private Integer id;
        private String name;
        private String pageUrl;
        private String shortName;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LeagueFixtures {
        private List<LeagueFixture> allMatches;
        private FirstUnplayedMatch firstUnplayedMatch;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FirstUnplayedMatch {
        private Integer firstUnplayedMatchIndex;
        private String firstUnplayedMatchId;
    }
}
