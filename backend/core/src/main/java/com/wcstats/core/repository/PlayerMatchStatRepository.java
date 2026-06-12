package com.wcstats.core.repository;

import com.wcstats.core.entity.PlayerMatchStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PlayerMatchStatRepository extends JpaRepository<PlayerMatchStat, Long> {
    List<PlayerMatchStat> findByMatchId(Long matchId);
    List<PlayerMatchStat> findByMatchIdAndTeamId(Long matchId, Integer teamId);
    void deleteByMatchId(Long matchId);

    @Query("SELECT COUNT(DISTINCT p.playerId) FROM PlayerMatchStat p")
    long countDistinctPlayers();
}
