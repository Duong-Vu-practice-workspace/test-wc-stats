package com.wcstats.core.dto.tltable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TlTable {

    private List<TlTeamRow> all;
    private List<TlTeamRow> home;
    private List<TlTeamRow> away;
    private List<TlTeamRowXg> xg;
}
