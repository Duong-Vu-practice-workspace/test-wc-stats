package com.wcstats.core.dto.tltable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TlGroupTable {

    private String ccode;

    @JsonProperty("leagueId")
    private Integer leagueId;

    @JsonProperty("pageUrl")
    private String pageUrl;

    @JsonProperty("leagueName")
    private String leagueName;

    private List<LegendItem> legend;
    private TlTable table;
    private List<Object> ongoing;
}
