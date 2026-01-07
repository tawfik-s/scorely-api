package com.shalash.escore.domain;

import static com.shalash.escore.domain.MatchTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MatchTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Match.class);
        Match match1 = getMatchSample1();
        Match match2 = new Match();
        assertThat(match1).isNotEqualTo(match2);

        match2.setId(match1.getId());
        assertThat(match1).isEqualTo(match2);

        match2 = getMatchSample2();
        assertThat(match1).isNotEqualTo(match2);
    }

    @Test
    void tournamentTest() {
        Match match = getMatchRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        match.setTournament(tournamentBack);
        assertThat(match.getTournament()).isEqualTo(tournamentBack);

        match.tournament(null);
        assertThat(match.getTournament()).isNull();
    }

    @Test
    void winningTeamTest() {
        Match match = getMatchRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        match.setWinningTeam(teamBack);
        assertThat(match.getWinningTeam()).isEqualTo(teamBack);

        match.winningTeam(null);
        assertThat(match.getWinningTeam()).isNull();
    }

    @Test
    void teamTest() {
        Match match = getMatchRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        match.addTeam(teamBack);
        assertThat(match.getTeams()).containsOnly(teamBack);

        match.removeTeam(teamBack);
        assertThat(match.getTeams()).doesNotContain(teamBack);

        match.teams(new HashSet<>(Set.of(teamBack)));
        assertThat(match.getTeams()).containsOnly(teamBack);

        match.setTeams(new HashSet<>());
        assertThat(match.getTeams()).doesNotContain(teamBack);
    }
}
