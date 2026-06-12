package com.wcstats.core.dto.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MatchHeader {

    @JsonProperty("matchPageUrl")
    private String matchPageUrl;

    @JsonProperty("matchScore")
    private MatchScore matchScore;
}
