package com.wcstats.core.dto.tltable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LegendItem {
    private String title;
    private String tKey;
    private String color;
    private List<Integer> indices;
}
