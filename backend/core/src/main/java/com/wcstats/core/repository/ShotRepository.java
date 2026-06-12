package com.wcstats.core.repository;

import com.wcstats.core.entity.Shot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ShotRepository extends JpaRepository<Shot, Long> {
    List<Shot> findByMatchId(Long matchId);
    List<Shot> findByMatchIdAndTeamId(Long matchId, Integer teamId);
    void deleteByMatchId(Long matchId);
}
