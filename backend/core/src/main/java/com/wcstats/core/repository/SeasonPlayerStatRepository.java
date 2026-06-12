package com.wcstats.core.repository;

import com.wcstats.core.entity.SeasonPlayerStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SeasonPlayerStatRepository extends JpaRepository<SeasonPlayerStat, Long> {
    List<SeasonPlayerStat> findByStatNameOrderByRankAsc(String statName);
    void deleteByStatName(String statName);
}
