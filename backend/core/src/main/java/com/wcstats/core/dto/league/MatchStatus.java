package com.wcstats.core.dto.league;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchStatus {

    private String utcTime;

    @JsonProperty("started")
    private Boolean started;

    @JsonProperty("finished")
    private Boolean finished;

    @JsonProperty("cancelled")
    private Boolean cancelled;

    @JsonProperty("awarded")
    private Boolean awarded;

    @JsonProperty("scoreStr")
    private String scoreStr;

    private StatusReason reason;
}
