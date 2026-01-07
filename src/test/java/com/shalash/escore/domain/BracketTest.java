package com.shalash.escore.domain;

import static com.shalash.escore.domain.BracketTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BracketTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Bracket.class);
        Bracket bracket1 = getBracketSample1();
        Bracket bracket2 = new Bracket();
        assertThat(bracket1).isNotEqualTo(bracket2);

        bracket2.setId(bracket1.getId());
        assertThat(bracket1).isEqualTo(bracket2);

        bracket2 = getBracketSample2();
        assertThat(bracket1).isNotEqualTo(bracket2);
    }

    @Test
    void tournamentTest() {
        Bracket bracket = getBracketRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        bracket.setTournament(tournamentBack);
        assertThat(bracket.getTournament()).isEqualTo(tournamentBack);

        bracket.tournament(null);
        assertThat(bracket.getTournament()).isNull();
    }
}
