package com.shalash.escore.domain;

import static com.shalash.escore.domain.GameTestSamples.*;
import static com.shalash.escore.domain.NewsTestSamples.*;
import static com.shalash.escore.domain.PlayerTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GameTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Game.class);
        Game game1 = getGameSample1();
        Game game2 = new Game();
        assertThat(game1).isNotEqualTo(game2);

        game2.setId(game1.getId());
        assertThat(game1).isEqualTo(game2);

        game2 = getGameSample2();
        assertThat(game1).isNotEqualTo(game2);
    }

    @Test
    void teamTest() {
        Game game = getGameRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        game.addTeam(teamBack);
        assertThat(game.getTeams()).containsOnly(teamBack);
        assertThat(teamBack.getGames()).containsOnly(game);

        game.removeTeam(teamBack);
        assertThat(game.getTeams()).doesNotContain(teamBack);
        assertThat(teamBack.getGames()).doesNotContain(game);

        game.teams(new HashSet<>(Set.of(teamBack)));
        assertThat(game.getTeams()).containsOnly(teamBack);
        assertThat(teamBack.getGames()).containsOnly(game);

        game.setTeams(new HashSet<>());
        assertThat(game.getTeams()).doesNotContain(teamBack);
        assertThat(teamBack.getGames()).doesNotContain(game);
    }

    @Test
    void playerTest() {
        Game game = getGameRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        game.addPlayer(playerBack);
        assertThat(game.getPlayers()).containsOnly(playerBack);
        assertThat(playerBack.getGames()).containsOnly(game);

        game.removePlayer(playerBack);
        assertThat(game.getPlayers()).doesNotContain(playerBack);
        assertThat(playerBack.getGames()).doesNotContain(game);

        game.players(new HashSet<>(Set.of(playerBack)));
        assertThat(game.getPlayers()).containsOnly(playerBack);
        assertThat(playerBack.getGames()).containsOnly(game);

        game.setPlayers(new HashSet<>());
        assertThat(game.getPlayers()).doesNotContain(playerBack);
        assertThat(playerBack.getGames()).doesNotContain(game);
    }

    @Test
    void tournamentTest() {
        Game game = getGameRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        game.addTournament(tournamentBack);
        assertThat(game.getTournaments()).containsOnly(tournamentBack);
        assertThat(tournamentBack.getGames()).containsOnly(game);

        game.removeTournament(tournamentBack);
        assertThat(game.getTournaments()).doesNotContain(tournamentBack);
        assertThat(tournamentBack.getGames()).doesNotContain(game);

        game.tournaments(new HashSet<>(Set.of(tournamentBack)));
        assertThat(game.getTournaments()).containsOnly(tournamentBack);
        assertThat(tournamentBack.getGames()).containsOnly(game);

        game.setTournaments(new HashSet<>());
        assertThat(game.getTournaments()).doesNotContain(tournamentBack);
        assertThat(tournamentBack.getGames()).doesNotContain(game);
    }

    @Test
    void newsTest() {
        Game game = getGameRandomSampleGenerator();
        News newsBack = getNewsRandomSampleGenerator();

        game.addNews(newsBack);
        assertThat(game.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getGames()).containsOnly(game);

        game.removeNews(newsBack);
        assertThat(game.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getGames()).doesNotContain(game);

        game.news(new HashSet<>(Set.of(newsBack)));
        assertThat(game.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getGames()).containsOnly(game);

        game.setNews(new HashSet<>());
        assertThat(game.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getGames()).doesNotContain(game);
    }
}
