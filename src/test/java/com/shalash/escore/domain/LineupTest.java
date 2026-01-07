package com.shalash.escore.domain;

import static com.shalash.escore.domain.LineupTestSamples.*;
import static com.shalash.escore.domain.MatchTestSamples.*;
import static com.shalash.escore.domain.PlayerTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LineupTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Lineup.class);
        Lineup lineup1 = getLineupSample1();
        Lineup lineup2 = new Lineup();
        assertThat(lineup1).isNotEqualTo(lineup2);

        lineup2.setId(lineup1.getId());
        assertThat(lineup1).isEqualTo(lineup2);

        lineup2 = getLineupSample2();
        assertThat(lineup1).isNotEqualTo(lineup2);
    }

    @Test
    void matchTest() {
        Lineup lineup = getLineupRandomSampleGenerator();
        Match matchBack = getMatchRandomSampleGenerator();

        lineup.setMatch(matchBack);
        assertThat(lineup.getMatch()).isEqualTo(matchBack);

        lineup.match(null);
        assertThat(lineup.getMatch()).isNull();
    }

    @Test
    void teamTest() {
        Lineup lineup = getLineupRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        lineup.setTeam(teamBack);
        assertThat(lineup.getTeam()).isEqualTo(teamBack);

        lineup.team(null);
        assertThat(lineup.getTeam()).isNull();
    }

    @Test
    void playerTest() {
        Lineup lineup = getLineupRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        lineup.addPlayer(playerBack);
        assertThat(lineup.getPlayers()).containsOnly(playerBack);

        lineup.removePlayer(playerBack);
        assertThat(lineup.getPlayers()).doesNotContain(playerBack);

        lineup.players(new HashSet<>(Set.of(playerBack)));
        assertThat(lineup.getPlayers()).containsOnly(playerBack);

        lineup.setPlayers(new HashSet<>());
        assertThat(lineup.getPlayers()).doesNotContain(playerBack);
    }
}
