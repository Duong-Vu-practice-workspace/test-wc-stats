package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "season_player_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeasonPlayerStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "stat_name", nullable = false)
    private String statName;
    @Column(name = "player_id", nullable = false)
    private Long playerId;
    @Column(name = "player_name")
    private String playerName;
    @Column(name = "country_code")
    private String countryCode;
    @Column(name = "team_id")
    private Integer teamId;
    @Column(name = "team_name")
    private String teamName;
    private Integer rank;
    private Double value;
    private String format;
    private Integer fractions;
    private Instant updatedAt = Instant.now();
}
