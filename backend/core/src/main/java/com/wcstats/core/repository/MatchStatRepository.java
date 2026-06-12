package com.wcstats.core.repository;

import com.wcstats.core.entity.MatchStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MatchStatRepository extends JpaRepository<MatchStat, Long> {
    List<MatchStat> findByMatchId(Long matchId);
    void deleteByMatchId(Long matchId);
}
