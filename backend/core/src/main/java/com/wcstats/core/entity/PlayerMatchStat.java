package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "player_match_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerMatchStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "match_id", nullable = false)
    private Long matchId;
    @Column(name = "player_id", nullable = false)
    private Long playerId;
    @Column(name = "player_name")
    private String playerName;
    @Column(name = "team_id")
    private Integer teamId;
    @Column(name = "team_name")
    private String teamName;
    @Column(name = "is_goalkeeper")
    private Boolean isGoalkeeper;
    @Column(name = "shirt_number")
    private String shirtNumber;
    @Column(name = "position_id")
    private Integer positionId;
    @Column(name = "stats", columnDefinition = "text")
    private String stats;
    @Column(name = "shotmap", columnDefinition = "text")
    private String shotmap;
    private Instant updatedAt = Instant.now();
}
