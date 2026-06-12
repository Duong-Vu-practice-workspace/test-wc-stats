package com.wcstats.core.dto.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Incident {

    @JsonProperty("type")
    private String type;

    @JsonProperty("time")
    private Integer time;

    @JsonProperty("overloadTime")
    private Integer overloadTime;

    @JsonProperty("timeStr")
    private String timeStr;

    @JsonProperty("isHome")
    private Boolean isHome;

    @JsonProperty("homeScore")
    private Integer homeScore;

    @JsonProperty("awayScore")
    private Integer awayScore;

    @JsonProperty("player")
    private IncidentPlayer player;

    @JsonProperty("card")
    private String card;

    @JsonProperty("assistInput")
    private String assistInput;
}
