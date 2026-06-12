package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {
    @Id
    private Long id;
    @Column(name = "home_team_id")
    private Integer homeTeamId;
    @Column(name = "home_team_name")
    private String homeTeamName;
    @Column(name = "home_score")
    private Integer homeScore;
    @Column(name = "away_team_id")
    private Integer awayTeamId;
    @Column(name = "away_team_name")
    private String awayTeamName;
    @Column(name = "away_score")
    private Integer awayScore;
    @Column(name = "home_score_half_time")
    private Integer homeScoreHalfTime;
    @Column(name = "away_score_half_time")
    private Integer awayScoreHalfTime;
    @Column(name = "group_name")
    private String groupName;
    private String round;
    @Column(name = "round_name")
    private String roundName;
    private String stage;
    @Column(name = "utc_time")
    private Instant utcTime;
    private Boolean started;
    private Boolean finished;
    private Boolean cancelled;
    private Boolean awarded;
    @Column(name = "status_short")
    private String statusShort;
    @Column(name = "status_long")
    private String statusLong;
    @Column(name = "status_raw", columnDefinition = "text")
    private String statusRaw;
    @Column(name = "info_box", columnDefinition = "text")
    private String infoBox;
    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();
}
