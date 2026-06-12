package com.wcstats.core.dto.season;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TopList {

    @JsonProperty("StatList")
    private List<StatEntry> statList;

    @JsonProperty("StatName")
    private String statName;

    @JsonProperty("Title")
    private String title;
}
