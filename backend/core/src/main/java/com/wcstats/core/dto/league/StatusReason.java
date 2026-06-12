package com.wcstats.core.dto.league;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatusReason {
    @JsonProperty("short")
    private String shortStr;

    @JsonProperty("long")
    private String longStr;
}
