package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "season_team_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeasonTeamStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "stat_name", nullable = false)
    private String statName;
    @Column(name = "team_id", nullable = false)
    private Integer teamId;
    @Column(name = "team_name")
    private String teamName;
    @Column(name = "country_code")
    private String countryCode;
    private Integer rank;
    private Double value;
    private String format;
    private Integer fractions;
    private Instant updatedAt = Instant.now();
}
