package com.shalash.escore.domain;

import static com.shalash.escore.domain.StandingTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StandingTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Standing.class);
        Standing standing1 = getStandingSample1();
        Standing standing2 = new Standing();
        assertThat(standing1).isNotEqualTo(standing2);

        standing2.setId(standing1.getId());
        assertThat(standing1).isEqualTo(standing2);

        standing2 = getStandingSample2();
        assertThat(standing1).isNotEqualTo(standing2);
    }

    @Test
    void teamTest() {
        Standing standing = getStandingRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        standing.setTeam(teamBack);
        assertThat(standing.getTeam()).isEqualTo(teamBack);

        standing.team(null);
        assertThat(standing.getTeam()).isNull();
    }

    @Test
    void tournamentTest() {
        Standing standing = getStandingRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        standing.setTournament(tournamentBack);
        assertThat(standing.getTournament()).isEqualTo(tournamentBack);

        standing.tournament(null);
        assertThat(standing.getTournament()).isNull();
    }
}
