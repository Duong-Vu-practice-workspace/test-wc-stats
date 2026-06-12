package com.wcstats.core.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "shotmap")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shot {
    @Id
    private Long eventId;
    @Column(name = "match_id", nullable = false)
    private Long matchId;
    @Column(name = "event_type")
    private String eventType;
    @Column(name = "team_id")
    private Integer teamId;
    @Column(name = "player_id")
    private Integer playerId;
    @Column(name = "player_name")
    private String playerName;
    private Double x;
    private Double y;
    private Integer min;
    @Column(name = "min_added")
    private Integer minAdded;
    @Column(name = "is_blocked")
    private Boolean isBlocked;
    @Column(name = "is_on_target")
    private Boolean isOnTarget;
    @Column(name = "blocked_x")
    private Double blockedX;
    @Column(name = "blocked_y")
    private Double blockedY;
    @Column(name = "goal_crossed_y")
    private Double goalCrossedY;
    @Column(name = "goal_crossed_z")
    private Double goalCrossedZ;
    @Column(name = "expected_goals")
    private Double expectedGoals;
    @Column(name = "expected_goals_on_target")
    private Double expectedGoalsOnTarget;
    @Column(name = "shot_type")
    private String shotType;
    private String situation;
    private String period;
    @Column(name = "is_own_goal")
    private Boolean isOwnGoal;
    @Column(name = "is_saved_off_line")
    private Boolean isSavedOffLine;
    @Column(name = "is_from_inside_box")
    private Boolean isFromInsideBox;
    @Column(name = "keeper_id")
    private Long keeperId;
    @Column(name = "team_color")
    private String teamColor;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    @Column(name = "full_name")
    private String fullName;
    @Column(name = "on_goal_shot", columnDefinition = "text")
    private String onGoalShot;
    private Instant updatedAt = Instant.now();
}
