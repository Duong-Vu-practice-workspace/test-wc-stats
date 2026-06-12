package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "standings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Standing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "group_name", nullable = false)
    private String groupName;
    @Column(name = "team_id", nullable = false)
    private Long teamId;
    @Column(name = "team_name")
    private String teamName;
    @Column(name = "team_short_name")
    private String teamShortName;
    private Integer played;
    private Integer wins;
    private Integer draws;
    private Integer losses;
    @Column(name = "goal_diff")
    private Integer goalDiff;
    private Integer points;
    private Integer position;
    @Column(name = "scores_str")
    private String scoresStr;
    @Column(name = "qual_color")
    private String qualColor;
    @Column(name = "home_played")
    private Integer homePlayed;
    @Column(name = "home_wins")
    private Integer homeWins;
    @Column(name = "home_draws")
    private Integer homeDraws;
    @Column(name = "home_losses")
    private Integer homeLosses;
    @Column(name = "home_goals_scored")
    private Integer homeGoalsScored;
    @Column(name = "home_points")
    private Integer homePoints;
    @Column(name = "home_position")
    private Integer homePosition;
    @Column(name = "away_played")
    private Integer awayPlayed;
    @Column(name = "away_wins")
    private Integer awayWins;
    @Column(name = "away_draws")
    private Integer awayDraws;
    @Column(name = "away_losses")
    private Integer awayLosses;
    @Column(name = "away_goals_scored")
    private Integer awayGoalsScored;
    @Column(name = "away_points")
    private Integer awayPoints;
    @Column(name = "away_position")
    private Integer awayPosition;
    private Double xg;
    @Column(name = "xg_conceded")
    private Double xgConceded;
    @Column(name = "expected_points")
    private Double expectedPoints;
    @Column(name = "xg_diff")
    private Double xgDiff;
    @Column(name = "x_position")
    private Integer xPosition;
    private Instant updatedAt = Instant.now();
}
