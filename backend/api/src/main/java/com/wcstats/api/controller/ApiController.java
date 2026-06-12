package com.wcstats.api.controller;

import com.wcstats.core.entity.*;
import com.wcstats.core.messaging.SyncTaskMessage;
import com.wcstats.core.messaging.SyncTaskProducer;
import com.wcstats.core.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final SyncTaskProducer syncTaskProducer;
    private final TeamRepository teamRepo;
    private final MatchRepository matchRepo;
    private final MatchStatRepository matchStatRepo;
    private final ShotRepository shotRepo;
    private final PlayerMatchStatRepository playerMatchStatRepo;
    private final StandingRepository standingRepo;
    private final SeasonPlayerStatRepository seasonPlayerStatRepo;
    private final SeasonTeamStatRepository seasonTeamStatRepo;
    private final MatchEventRepository matchEventRepo;

    // ========== SYNC ==========
    @PostMapping("/sync/full")
    public ResponseEntity<Map<String, String>> fullSync() {
        syncTaskProducer.sendTask(SyncTaskMessage.of(SyncTaskMessage.TaskType.FULL_SYNC));
        return ResponseEntity.ok(Map.of("status", "accepted", "message", "Full sync task queued"));
    }

    @PostMapping("/sync/standings")
    public ResponseEntity<Map<String, String>> syncStandings() {
        syncTaskProducer.sendTask(SyncTaskMessage.of(SyncTaskMessage.TaskType.STANDINGS));
        return ResponseEntity.ok(Map.of("status", "accepted"));
    }

    @PostMapping("/sync/matches")
    public ResponseEntity<Map<String, String>> syncMatches() {
        syncTaskProducer.sendTask(SyncTaskMessage.of(SyncTaskMessage.TaskType.MATCHES));
        return ResponseEntity.ok(Map.of("status", "accepted"));
    }

    @PostMapping("/sync/match/{matchId}")
    public ResponseEntity<Map<String, String>> syncMatchDetails(@PathVariable Long matchId) {
        syncTaskProducer.sendTask(SyncTaskMessage.matchDetail(matchId));
        return ResponseEntity.ok(Map.of("status", "accepted"));
    }

    @PostMapping("/sync/all-match-details")
    public ResponseEntity<Map<String, String>> syncAllMatchDetails() {
        syncTaskProducer.sendTask(SyncTaskMessage.of(SyncTaskMessage.TaskType.ALL_MATCH_DETAILS));
        return ResponseEntity.ok(Map.of("status", "accepted"));
    }

    @PostMapping("/sync/season-stats")
    public ResponseEntity<Map<String, String>> syncSeasonStats() {
        syncTaskProducer.sendTask(SyncTaskMessage.of(SyncTaskMessage.TaskType.SEASON_PLAYER_STATS));
        syncTaskProducer.sendTask(SyncTaskMessage.of(SyncTaskMessage.TaskType.SEASON_TEAM_STATS));
        return ResponseEntity.ok(Map.of("status", "accepted"));
    }

    // ========== DATA ==========
    @GetMapping("/teams")
    public List<Team> getTeams() {
        return teamRepo.findAll();
    }

    @GetMapping("/teams/{id}")
    public ResponseEntity<Team> getTeam(@PathVariable Long id) {
        return teamRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/matches")
    public List<Match> getMatches(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String group) {
        if ("live".equals(status)) {
            return matchRepo.findByStartedTrueAndFinishedFalseOrderByUtcTimeAsc();
        } else if ("finished".equals(status)) {
            return matchRepo.findByFinishedTrueOrderByUtcTimeDesc();
        }
        return matchRepo.findAllByOrderByUtcTimeAsc();
    }

    @GetMapping("/matches/{id}")
    public ResponseEntity<Match> getMatch(@PathVariable Long id) {
        return matchRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/matches/{id}/stats")
    public List<MatchStat> getMatchStats(@PathVariable Long id) {
        return matchStatRepo.findByMatchId(id);
    }

    @GetMapping("/matches/{id}/shots")
    public List<Shot> getMatchShots(@PathVariable Long id) {
        return shotRepo.findByMatchId(id);
    }

    @GetMapping("/matches/{id}/players")
    public List<PlayerMatchStat> getMatchPlayers(@PathVariable Long id) {
        return playerMatchStatRepo.findByMatchId(id);
    }

    @GetMapping("/matches/{id}/events")
    public List<MatchEvent> getMatchEvents(@PathVariable Long id) {
        return matchEventRepo.findByMatchIdOrderByTimeAscOverloadTimeAsc(id);
    }

    @GetMapping("/standings")
    public List<Standing> getStandings(
            @RequestParam(required = false) String group) {
        if (group != null) {
            return standingRepo.findByGroupNameOrderByPositionAsc(group);
        }
        return standingRepo.findAllByOrderByGroupNameAscPositionAsc();
    }

    @GetMapping("/standings/groups")
    public List<String> getGroups() {
        List<Standing> all = standingRepo.findAll();
        Set<String> groups = new TreeSet<>();
        for (Standing s : all) {
            groups.add(s.getGroupName());
        }
        return new ArrayList<>(groups);
    }

    @GetMapping("/stats/players/{statName}")
    public List<SeasonPlayerStat> getPlayerStat(@PathVariable String statName) {
        return seasonPlayerStatRepo.findByStatNameOrderByRankAsc(statName);
    }

    @GetMapping("/stats/teams/{statName}")
    public List<SeasonTeamStat> getTeamStat(@PathVariable String statName) {
        return seasonTeamStatRepo.findByStatNameOrderByRankAsc(statName);
    }

    @GetMapping("/stats/player-stat-names")
    public ResponseEntity<List<String>> getPlayerStatNames() {
        List<SeasonPlayerStat> all = seasonPlayerStatRepo.findAll();
        Set<String> names = new TreeSet<>();
        for (SeasonPlayerStat s : all) {
            names.add(s.getStatName());
        }
        return ResponseEntity.ok(new ArrayList<>(names));
    }

    @GetMapping("/stats/team-stat-names")
    public ResponseEntity<List<String>> getTeamStatNames() {
        List<SeasonTeamStat> all = seasonTeamStatRepo.findAll();
        Set<String> names = new TreeSet<>();
        for (SeasonTeamStat s : all) {
            names.add(s.getStatName());
        }
        return ResponseEntity.ok(new ArrayList<>(names));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok", "service", "wc-stats-api"));
    }

    @GetMapping("/stats/dashboard")
    public Map<String, Object> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalMatches", matchRepo.count());
        dashboard.put("finishedMatches", matchRepo.countByFinishedTrue());
        dashboard.put("totalTeams", teamRepo.count());
        dashboard.put("totalPlayers", playerMatchStatRepo.countDistinctPlayers());
        dashboard.put("totalStandings", standingRepo.count());
        dashboard.put("totalPlayerStats", seasonPlayerStatRepo.count());
        dashboard.put("totalTeamStats", seasonTeamStatRepo.count());
        dashboard.put("totalShots", shotRepo.count());
        return dashboard;
    }

    @GetMapping("/stats/top-scorers")
    public List<Map<String, Object>> getTopScorers() {
        List<MatchEvent> goals = matchEventRepo.findByType("Goal");
        Map<String, long[]> grouped = new LinkedHashMap<>();
        for (MatchEvent e : goals) {
            String name = e.getPlayerName() != null ? e.getPlayerName() : "Unknown";
            String team = e.getHomeScore() != null ? "Home" : "Away";
            grouped.computeIfAbsent(name + "|" + team, k -> new long[]{0, 0})[0]++;
        }
        return grouped.entrySet().stream()
                .map(e -> {
                    String[] parts = e.getKey().split("\\|");
                    Map<String, Object> row = new HashMap<>();
                    row.put("playerName", parts[0]);
                    row.put("teamName", parts[1]);
                    row.put("goals", e.getValue()[0]);
                    return row;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("goals"), (Long) a.get("goals")))
                .limit(15)
                .toList();
    }
}
