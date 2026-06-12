package com.wcstats.core.dto.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlayerStatEntry {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("teamId")
    private Integer teamId;

    @JsonProperty("teamName")
    private String teamName;

    @JsonProperty("isGoalkeeper")
    private Boolean isGoalkeeper;

    @JsonProperty("shirtNumber")
    private String shirtNumber;

    @JsonProperty("positionId")
    private Integer positionId;

    @JsonProperty("stats")
    private Object stats;

    @JsonProperty("shotmap")
    private Object shotmap;
}
