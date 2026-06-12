package com.wcstats.core.repository;

import com.wcstats.core.entity.Standing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StandingRepository extends JpaRepository<Standing, Long> {
    List<Standing> findByGroupNameOrderByPositionAsc(String groupName);
    List<Standing> findAllByOrderByGroupNameAscPositionAsc();
    Optional<Standing> findByGroupNameAndTeamId(String groupName, Long teamId);
    void deleteByGroupName(String groupName);
}
