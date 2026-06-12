package com.wcstats.core.repository;

import com.wcstats.core.entity.SeasonTeamStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SeasonTeamStatRepository extends JpaRepository<SeasonTeamStat, Long> {
    List<SeasonTeamStat> findByStatNameOrderByRankAsc(String statName);
    void deleteByStatName(String statName);
}
