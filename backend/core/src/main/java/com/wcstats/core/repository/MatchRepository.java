package com.wcstats.core.repository;

import com.wcstats.core.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    List<Match> findByFinishedTrueOrderByUtcTimeDesc();
    List<Match> findByStartedTrueAndFinishedFalseOrderByUtcTimeAsc();
    List<Match> findAllByOrderByUtcTimeAsc();
    long countByFinishedTrue();

    @Query("SELECT DISTINCT m.groupName FROM Match m WHERE m.groupName IS NOT NULL ORDER BY m.groupName")
    List<String> findDistinctGroups();
}
