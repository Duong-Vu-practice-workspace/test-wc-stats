package com.wcstats.core.dto.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatsItem {

    private String title;
    private String key;
    private List<Map<String, Object>> stats;
}
