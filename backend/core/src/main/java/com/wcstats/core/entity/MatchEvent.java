package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "match_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "match_id", nullable = false)
    private Long matchId;
    private String type;
    private Integer time;
    @Column(name = "overload_time")
    private Integer overloadTime;
    @Column(name = "time_str")
    private String timeStr;
    @Column(name = "is_home")
    private Boolean isHome;
    @Column(name = "home_score")
    private Integer homeScore;
    @Column(name = "away_score")
    private Integer awayScore;
    @Column(name = "player_id")
    private Long playerId;
    @Column(name = "player_name")
    private String playerName;
    @Column(name = "player_profile_url")
    private String playerProfileUrl;
    @Column(name = "card_type")
    private String cardType;
    @Column(name = "card_description")
    private String cardDescription;
    @Column(name = "assist_player_id")
    private Long assistPlayerId;
    @Column(name = "assist_player_name")
    private String assistPlayerName;
    @Column(name = "goals_str")
    private String goalsStr;
    @Column(name = "raw_event", columnDefinition = "text")
    private String rawEvent;
    private Instant updatedAt = Instant.now();
}
