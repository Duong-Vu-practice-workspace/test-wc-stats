package com.wcstats.core.dto.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatsValue {

    private String value;
    private Integer total;
}
