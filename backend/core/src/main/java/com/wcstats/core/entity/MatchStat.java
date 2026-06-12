package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "match_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "match_id", nullable = false)
    private Long matchId;
    @Column(name = "stat_key")
    private String statKey;
    private String title;
    @Column(name = "home_value")
    private String homeValue;
    @Column(name = "away_value")
    private String awayValue;
    @Column(name = "home_total")
    private Integer homeTotal;
    @Column(name = "away_total")
    private Integer awayTotal;
    private Instant updatedAt = Instant.now();
}
