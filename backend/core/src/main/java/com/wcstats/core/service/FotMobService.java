package com.wcstats.core.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wcstats.core.dto.league.LeagueFixture;
import com.wcstats.core.dto.league.LeagueResponse;
import com.wcstats.core.dto.match.*;
import com.wcstats.core.dto.season.SeasonStatResponse;
import com.wcstats.core.dto.season.StatEntry;
import com.wcstats.core.dto.tltable.*;
import com.wcstats.core.entity.*;
import com.wcstats.core.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FotMobService {

    private static final String BASE_URL = "https://www.fotmob.com/api";
    private static final String DATA_URL = "https://data.fotmob.com/stats";
    private static final int LEAGUE_ID = 77;
    private static final int SEASON_ID = 24254;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final TeamRepository teamRepo;
    private final MatchRepository matchRepo;
    private final MatchStatRepository matchStatRepo;
    private final ShotRepository shotRepo;
    private final PlayerMatchStatRepository playerMatchStatRepo;
    private final StandingRepository standingRepo;
    private final SeasonPlayerStatRepository seasonPlayerStatRepo;
    private final SeasonTeamStatRepository seasonTeamStatRepo;
    private final MatchEventRepository matchEventRepo;

    // ========== HTTP ==========

    private <T> T fetch(String url, Class<T> responseType) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36");
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.GET, entity, responseType);
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch {}: {}", url, e.getMessage(), e);
            return null;
        }
    }

    private <T> T fetch(String url, org.springframework.core.ParameterizedTypeReference<T> typeRef) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36");
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.GET, entity, typeRef);
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch {}: {}", url, e.getMessage());
            return null;
        }
    }

    // ========== STANDINGS ==========

    @Transactional
    public void fetchAndSaveStandings() {
        log.info("Fetching standings...");
        var root = fetch(BASE_URL + "/data/tltable?leagueId=" + LEAGUE_ID,
                new org.springframework.core.ParameterizedTypeReference<List<TlTableResponse>>() {});
        if (root == null || root.isEmpty()) return;

        TlTableData data = root.get(0).getData();
        if (data == null || data.getTables() == null) return;

        for (TlGroupTable table : data.getTables()) {
            String groupName = table.getLeagueName().replace("Grp. ", "");
            TlTable tlTable = table.getTable();
            if (tlTable == null) continue;

            if (tlTable.getAll() != null) {
                for (TlTeamRow row : tlTable.getAll()) {
                    saveTeam(row.getId(), row.getName(), row.getShortName());
                    upsertStandingAll(row, groupName);
                }
            }
            if (tlTable.getHome() != null) {
                for (TlTeamRow row : tlTable.getHome()) {
                    upsertStandingHome(row, groupName);
                }
            }
            if (tlTable.getAway() != null) {
                for (TlTeamRow row : tlTable.getAway()) {
                    upsertStandingAway(row, groupName);
                }
            }
            if (tlTable.getXg() != null) {
                for (TlTeamRowXg row : tlTable.getXg()) {
                    upsertStandingXg(row, groupName);
                }
            }
        }
        log.info("Standings saved.");
    }

    private void upsertStandingAll(TlTeamRow t, String groupName) {
        Long teamId = t.getId();
        Standing s = standingRepo.findByGroupNameAndTeamId(groupName, teamId)
                .orElse(Standing.builder().groupName(groupName).teamId(teamId).build());
        s.setTeamName(t.getName());
        s.setTeamShortName(t.getShortName());
        s.setPlayed(t.getPlayed());
        s.setWins(t.getWins());
        s.setDraws(t.getDraws());
        s.setLosses(t.getLosses());
        s.setGoalDiff(t.getGoalConDiff());
        s.setPoints(t.getPts());
        s.setPosition(t.getIdx());
        s.setScoresStr(t.getScoresStr());
        s.setQualColor(t.getQualColor());
        s.setUpdatedAt(Instant.now());
        standingRepo.save(s);
    }

    private void upsertStandingHome(TlTeamRow t, String groupName) {
        Long teamId = t.getId();
        Standing s = standingRepo.findByGroupNameAndTeamId(groupName, teamId)
                .orElse(Standing.builder().groupName(groupName).teamId(teamId)
                        .teamName(t.getName()).teamShortName(t.getShortName()).build());
        s.setHomePlayed(t.getPlayed());
        s.setHomeWins(t.getWins());
        s.setHomeDraws(t.getDraws());
        s.setHomeLosses(t.getLosses());
        s.setHomeGoalsScored(t.getGoalsScored());
        s.setHomePoints(t.getPts());
        s.setHomePosition(t.getIdx());
        s.setUpdatedAt(Instant.now());
        standingRepo.save(s);
    }

    private void upsertStandingAway(TlTeamRow t, String groupName) {
        Long teamId = t.getId();
        Standing s = standingRepo.findByGroupNameAndTeamId(groupName, teamId)
                .orElse(Standing.builder().groupName(groupName).teamId(teamId)
                        .teamName(t.getName()).teamShortName(t.getShortName()).build());
        s.setAwayPlayed(t.getPlayed());
        s.setAwayWins(t.getWins());
        s.setAwayDraws(t.getDraws());
        s.setAwayLosses(t.getLosses());
        s.setAwayGoalsScored(t.getGoalsScored());
        s.setAwayPoints(t.getPts());
        s.setAwayPosition(t.getIdx());
        s.setUpdatedAt(Instant.now());
        standingRepo.save(s);
    }

    private void upsertStandingXg(TlTeamRowXg t, String groupName) {
        Long teamId = t.getId();
        Standing s = standingRepo.findByGroupNameAndTeamId(groupName, teamId)
                .orElse(Standing.builder().groupName(groupName).teamId(teamId)
                        .teamName(t.getName()).teamShortName(t.getShortName()).build());
        s.setXg(t.getXg());
        s.setXgConceded(t.getXgConceded());
        s.setExpectedPoints(t.getXPoints());
        s.setXgDiff(t.getXgDiff());
        s.setXPosition(t.getXPosition());
        s.setUpdatedAt(Instant.now());
        standingRepo.save(s);
    }

    // ========== MATCHES ==========

    @Transactional
    public void fetchAndSaveMatches() {
        log.info("Fetching matches...");
        LeagueResponse root = fetch(BASE_URL + "/data/leagues?id=" + LEAGUE_ID, LeagueResponse.class);
        if (root == null || root.getFixtures() == null || root.getFixtures().getAllMatches() == null) return;

        int count = 0;
        for (LeagueFixture m : root.getFixtures().getAllMatches()) {
            saveMatchFromLeague(m);
            count++;
        }
        log.info("Saved {} matches.", count);
    }

    private void saveMatchFromLeague(LeagueFixture m) {
        Long matchId = Long.parseLong(m.getId());
        Match match = matchRepo.findById(matchId)
                .orElse(Match.builder().id(matchId).build());

        if (m.getHome() != null) {
            match.setHomeTeamId(Integer.parseInt(m.getHome().getId()));
            match.setHomeTeamName(m.getHome().getName());
        }
        if (m.getAway() != null) {
            match.setAwayTeamId(Integer.parseInt(m.getAway().getId()));
            match.setAwayTeamName(m.getAway().getName());
        }

        if (m.getStatus() != null) {
            match.setStatusShort(m.getStatus().getReason() != null ? m.getStatus().getReason().getShortStr() : null);
            match.setStatusLong(m.getStatus().getReason() != null ? m.getStatus().getReason().getLongStr() : null);

            if (m.getStatus().getScoreStr() != null && m.getStatus().getScoreStr().contains("-")) {
                String[] parts = m.getStatus().getScoreStr().split("-");
                try {
                    match.setHomeScore(Integer.parseInt(parts[0].trim()));
                    match.setAwayScore(Integer.parseInt(parts[1].trim()));
                } catch (NumberFormatException ignored) {
                }
            }

            if (m.getStatus().getUtcTime() != null) {
                match.setUtcTime(Instant.parse(m.getStatus().getUtcTime()));
            }
            match.setStarted(m.getStatus().getStarted());
            match.setFinished(m.getStatus().getFinished());
            match.setCancelled(m.getStatus().getCancelled());
            match.setAwarded(m.getStatus().getAwarded());
        }

        match.setGroupName(m.getGroup());
        match.setRound(m.getRound());
        match.setRoundName(m.getRoundName() != null ? String.valueOf(m.getRoundName()) : null);

        match.setUpdatedAt(Instant.now());
        matchRepo.save(match);

        if (match.getHomeTeamId() != null) saveTeam(match.getHomeTeamId().longValue(), match.getHomeTeamName(), null);
        if (match.getAwayTeamId() != null) saveTeam(match.getAwayTeamId().longValue(), match.getAwayTeamName(), null);
    }

    // ========== MATCH DETAILS ==========

    @Transactional
    public void fetchAndSaveMatchDetails(Long matchId) {
        log.info("Fetching match details for {}...", matchId);
        MatchDetailResponse root = fetch(BASE_URL + "/data/matchDetails?matchId=" + matchId, MatchDetailResponse.class);
        if (root == null) return;

        if (root.getHeader() != null && root.getHeader().getTeams() != null) {
            matchRepo.findById(matchId).ifPresent(m -> {
                for (var team : root.getHeader().getTeams()) {
                    if (team.getScore() != null) {
                        if (m.getHomeTeamId() != null && team.getId() != null && team.getId().equals(m.getHomeTeamId().longValue())) {
                            m.setHomeScore(team.getScore());
                        } else if (m.getAwayTeamId() != null && team.getId() != null && team.getId().equals(m.getAwayTeamId().longValue())) {
                            m.setAwayScore(team.getScore());
                        }
                    }
                }
                m.setUpdatedAt(Instant.now());
                matchRepo.save(m);
            });
        }

        if (root.getContent() == null) return;
        MatchDetailResponse.MatchContent content = root.getContent();

        if (content.getStats() != null && content.getStats().getPeriods() != null) {
            matchStatRepo.deleteByMatchId(matchId);
            StatsPeriod allPeriod = content.getStats().getPeriods().get("All");
            if (allPeriod != null && allPeriod.getStats() != null) {
                for (StatsItem item : allPeriod.getStats()) {
                    if (item.getStats() == null) continue;
                    for (var statEntry : item.getStats()) {
                        String statTitle = (String) statEntry.get("title");
                        String statKey = (String) statEntry.get("key");
                        Object statsArr = statEntry.get("stats");
                        if (statsArr instanceof List<?> statsList && statsList.size() >= 2) {
                            String homeVal = statsList.get(0) != null ? String.valueOf(statsList.get(0)) : null;
                            String awayVal = statsList.get(1) != null ? String.valueOf(statsList.get(1)) : null;
                            MatchStat stat = MatchStat.builder()
                                    .matchId(matchId)
                                    .statKey(statKey)
                                    .title(statTitle)
                                    .homeValue(homeVal)
                                    .awayValue(awayVal)
                                    .updatedAt(Instant.now())
                                    .build();
                            matchStatRepo.save(stat);
                        }
                    }
                }
            }
        }

        if (content.getShotmap() != null && content.getShotmap().getShots() != null) {
            shotRepo.deleteByMatchId(matchId);
            for (ShotEntry s : content.getShotmap().getShots()) {
                Shot shot = Shot.builder()
                        .matchId(matchId)
                        .eventId(s.getId())
                        .eventType(s.getEventType())
                        .teamId(s.getTeamId())
                        .playerId(s.getPlayerId())
                        .playerName(s.getPlayerName())
                        .x(s.getX())
                        .y(s.getY())
                        .min(s.getMin())
                        .minAdded(s.getMinAdded())
                        .isBlocked(s.getIsBlocked())
                        .isOnTarget(s.getIsOnTarget())
                        .blockedX(s.getBlockedX())
                        .blockedY(s.getBlockedY())
                        .goalCrossedY(s.getGoalCrossedY())
                        .goalCrossedZ(s.getGoalCrossedZ())
                        .expectedGoals(s.getExpectedGoals())
                        .expectedGoalsOnTarget(s.getExpectedGoalsOnTarget())
                        .shotType(s.getShotType())
                        .situation(s.getSituation())
                        .period(s.getPeriod())
                        .isOwnGoal(s.getIsOwnGoal())
                        .isSavedOffLine(s.getIsSavedOffLine())
                        .isFromInsideBox(s.getIsFromInsideBox())
                        .keeperId(s.getKeeperId())
                        .teamColor(s.getTeamColor())
                        .firstName(s.getFirstName())
                        .lastName(s.getLastName())
                        .fullName(s.getFullName())
                        .onGoalShot(s.getOnGoalShot() != null ? s.getOnGoalShot().toString() : null)
                        .updatedAt(Instant.now())
                        .build();
                shotRepo.save(shot);
            }
        }

        if (content.getPlayerStats() != null) {
            playerMatchStatRepo.deleteByMatchId(matchId);
            for (Map.Entry<String, PlayerStatEntry> entry : content.getPlayerStats().entrySet()) {
                PlayerStatEntry p = entry.getValue();
                PlayerMatchStat pms = PlayerMatchStat.builder()
                        .matchId(matchId)
                        .playerId(p.getId())
                        .playerName(p.getName())
                        .teamId(p.getTeamId())
                        .teamName(p.getTeamName())
                        .isGoalkeeper(p.getIsGoalkeeper())
                        .shirtNumber(p.getShirtNumber())
                        .positionId(p.getPositionId())
                        .stats(p.getStats() != null ? writeJson(p.getStats()) : null)
                        .shotmap(p.getShotmap() != null ? writeJson(p.getShotmap()) : null)
                        .updatedAt(Instant.now())
                        .build();
                playerMatchStatRepo.save(pms);
            }
        }

        if (content.getMatchFacts() != null && content.getMatchFacts().getEvents() != null
                && content.getMatchFacts().getEvents().getEvents() != null) {
            matchEventRepo.deleteByMatchId(matchId);
            for (Incident inc : content.getMatchFacts().getEvents().getEvents()) {
                if (inc.getType() == null) continue;
                MatchEvent event = MatchEvent.builder()
                        .matchId(matchId)
                        .type(inc.getType())
                        .time(inc.getTime())
                        .overloadTime(inc.getOverloadTime())
                        .timeStr(inc.getTimeStr())
                        .isHome(inc.getIsHome())
                        .homeScore(inc.getHomeScore())
                        .awayScore(inc.getAwayScore())
                        .build();
                if (inc.getPlayer() != null) {
                    event.setPlayerId(inc.getPlayer().getId());
                    event.setPlayerName(inc.getPlayer().getName());
                    event.setPlayerProfileUrl(inc.getPlayer().getProfileUrl());
                }
                if ("Card".equals(inc.getType())) {
                    event.setCardType(inc.getCard());
                }
                if (inc.getAssistInput() != null) {
                    event.setAssistPlayerName(inc.getAssistInput());
                }
                event.setUpdatedAt(Instant.now());
                matchEventRepo.save(event);
            }
        }

        log.info("Match details saved for {}.", matchId);
    }

    // ========== SEASON STATS ==========

    @Transactional
    public void fetchAndSaveSeasonPlayerStats(String statName) {
        log.info("Fetching season player stats: {}...", statName);
        SeasonStatResponse root = fetch(DATA_URL + "/" + LEAGUE_ID + "/season/" + SEASON_ID + "/" + statName + ".json",
                SeasonStatResponse.class);
        if (root == null || root.getTopLists() == null) return;

        seasonPlayerStatRepo.deleteByStatName(statName);
        for (var tl : root.getTopLists()) {
            if (tl.getStatList() == null) continue;
            for (StatEntry s : tl.getStatList()) {
                SeasonPlayerStat sps = SeasonPlayerStat.builder()
                        .statName(statName)
                        .playerId(s.getId())
                        .playerName(s.getParticipant())
                        .countryCode(s.getCountryCode())
                        .teamId(s.getTeamId())
                        .teamName(s.getTeam())
                        .rank(s.getRank())
                        .value(s.getValue())
                        .updatedAt(Instant.now())
                        .build();
                seasonPlayerStatRepo.save(sps);
            }
        }
    }

    @Transactional
    public void fetchAndSaveSeasonTeamStats(String statName) {
        log.info("Fetching season team stats: {}...", statName);
        SeasonStatResponse root = fetch(DATA_URL + "/" + LEAGUE_ID + "/season/" + SEASON_ID + "/" + statName + ".json",
                SeasonStatResponse.class);
        if (root == null || root.getTopLists() == null) return;

        seasonTeamStatRepo.deleteByStatName(statName);
        for (var tl : root.getTopLists()) {
            if (tl.getStatList() == null) continue;
            for (StatEntry s : tl.getStatList()) {
                SeasonTeamStat sts = SeasonTeamStat.builder()
                        .statName(statName)
                        .teamId(s.getTeamId())
                        .teamName(s.getParticipant())
                        .countryCode(s.getCountryCode())
                        .rank(s.getRank())
                        .value(s.getValue())
                        .updatedAt(Instant.now())
                        .build();
                seasonTeamStatRepo.save(sts);
            }
        }
    }

    // ========== BATCH FETCH ==========

    public void fetchAllFinishedMatchDetails() {
        List<Match> finished = matchRepo.findByFinishedTrueOrderByUtcTimeDesc();
        log.info("Fetching details for {} finished matches...", finished.size());
        for (Match m : finished) {
            try {
                fetchAndSaveMatchDetails(m.getId());
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void fetchAllSeasonPlayerStats() {
        for (String stat : List.of(
                "goals", "goal_assist", "rating", "expected_goals",
                "expected_assists", "total_tackle", "interception",
                "effective_clearance", "defensive_contributions",
                "clean_sheet", "saves")) {
            try { fetchAndSaveSeasonPlayerStats(stat); Thread.sleep(1000); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
        }
    }

    public void fetchAllSeasonTeamStats() {
        for (String stat : List.of(
                "goals_team", "expected_goals_team", "_xg_diff_team",
                "possession_percentage_team", "ontarget_scoring_att_team",
                "big_chance_team", "clean_sheet_team", "total_tackle_team",
                "interception_team", "effective_clearance_team")) {
            try { fetchAndSaveSeasonTeamStats(stat); Thread.sleep(1000); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
        }
    }

    public void fullSync() {
        log.info("Starting full sync...");
        fetchAndSaveStandings();
        fetchAndSaveMatches();
        fetchAllFinishedMatchDetails();
        fetchAllSeasonPlayerStats();
        fetchAllSeasonTeamStats();
        log.info("Full sync completed.");
    }

    // ========== HELPERS ==========

    private void saveTeam(Long id, String name, String shortName) {
        Team team = teamRepo.findById(id).orElse(Team.builder().id(id).name(name).shortName(shortName).build());
        if (name != null) team.setName(name);
        if (shortName != null) team.setShortName(shortName);
        team.setUpdatedAt(Instant.now());
        teamRepo.save(team);
    }

    private String writeJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("Failed to serialize to JSON: {}", e.getMessage());
            return obj.toString();
        }
    }
}
