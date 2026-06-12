package com.wcstats.core.dto.season;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatEntry {

    @JsonProperty("ParticiantId")
    private Long id;

    @JsonProperty("ParticipantName")
    private String participant;

    @JsonProperty("ParticipantCountryCode")
    private String countryCode;

    @JsonProperty("TeamId")
    private Integer teamId;

    @JsonProperty("TeamName")
    private String team;

    @JsonProperty("Rank")
    private Integer rank;

    @JsonProperty("StatValue")
    private Double value;
}
