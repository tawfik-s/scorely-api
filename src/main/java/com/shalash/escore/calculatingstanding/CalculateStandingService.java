package com.shalash.escore.calculatingstanding;

import com.shalash.escore.domain.Match;
import com.shalash.escore.domain.Team;
import com.shalash.escore.domain.Tournament;
import com.shalash.escore.domain.enumeration.MatchStatus;
import com.shalash.escore.repository.MatchRepositoryMod;
import com.shalash.escore.repository.TournamentRepository;
import com.shalash.escore.service.dto.StandingDTO;
import com.shalash.escore.service.mapper.TeamMapper;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CalculateStandingService {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private MatchRepositoryMod matchRepository;

    @Autowired
    private TeamMapper teamMapper;

    @Transactional(readOnly = true)
    public List<StandingDTO> getStandingsByCalculation(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId).orElseThrow();
        int winningPoints = tournament.getWinningPoints();
        int drawPoints = tournament.getDrawPoints();
        int losingPoints = tournament.getLosingPoints();

        List<Match> matches = matchRepository.findByTournament_Id(tournamentId);
        Map<Long, StandingDTO> teamStandingsMap = new HashMap<>();

        for (Match match : matches) {
            if (match.getStatus() == MatchStatus.FINISHED) {
                if (match.getWinningTeam() != null) {
                    Team winningTeam = match.getWinningTeam();
                    StandingDTO winner = teamStandingsMap.getOrDefault(winningTeam.getId(), new StandingDTO());
                    winner.setWins((winner.getWins() == null ? 0 : winner.getWins()) + 1);
                    winner.setTeam(teamMapper.toDto(winningTeam));
                    teamStandingsMap.put(winningTeam.getId(), winner);

                    for (Team team : match.getTeams()) {
                        if (!team.getId().equals(winningTeam.getId())) {
                            StandingDTO loser = teamStandingsMap.getOrDefault(team.getId(), new StandingDTO());
                            loser.setLosses((loser.getLosses() == null ? 0 : loser.getLosses()) + 1);
                            loser.setTeam(teamMapper.toDto(team));
                            teamStandingsMap.put(team.getId(), loser);
                        }
                    }
                } else { // draw
                    for (Team team : match.getTeams()) {
                        StandingDTO standing = teamStandingsMap.getOrDefault(team.getId(), new StandingDTO());
                        standing.setDraws((standing.getDraws() == null ? 0 : standing.getDraws()) + 1);
                        standing.setTeam(teamMapper.toDto(team));
                        teamStandingsMap.put(team.getId(), standing);
                    }
                }
            }
        }

        teamStandingsMap.forEach((k, v) -> {
            if (v.getWins() == null) v.setWins(0);
            if (v.getDraws() == null) v.setDraws(0);
            if (v.getLosses() == null) v.setLosses(0);

            int totalPoints = (v.getWins() * winningPoints) + (v.getDraws() * drawPoints) + (v.getLosses() * losingPoints);
            v.setPoints(totalPoints);
        });

        return teamStandingsMap.values().stream().sorted((a, b) -> b.getPoints().compareTo(a.getPoints())).toList();
    }
}
