package com.wcstats.core.dto.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchDetailResponse {

    private MatchGeneral general;
    private MatchHeader header;
    private MatchContent content;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MatchGeneral {
        private String matchId;
        private Integer leagueId;
        private String leagueName;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MatchHeader {
        private List<HeaderTeam> teams;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class HeaderTeam {
            private String name;
            private Long id;
            private Integer score;
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MatchContent {
        @JsonProperty("matchFacts")
        private MatchFacts matchFacts;

        private MatchStats stats;
        private Shotmap shotmap;
        private Map<String, PlayerStatEntry> playerStats;
        private List<Incident> incidents;
        private Object infoBox;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MatchFacts {
        private MatchFactsEvents events;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class MatchFactsEvents {
            private List<Incident> events;
        }
    }
}
