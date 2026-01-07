package com.shalash.escore.repository;

import com.shalash.escore.domain.Match;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MatchRepositoryMod extends JpaRepository<Match, Long> {
    List<Match> findByTournament_Id(Long tournamentId);
}
