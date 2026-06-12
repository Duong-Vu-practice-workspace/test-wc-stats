package com.wcstats.core.repository;

import com.wcstats.core.entity.MatchEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MatchEventRepository extends JpaRepository<MatchEvent, Long> {
    List<MatchEvent> findByMatchIdOrderByTimeAscOverloadTimeAsc(Long matchId);
    void deleteByMatchId(Long matchId);
    List<MatchEvent> findByType(String type);
}
