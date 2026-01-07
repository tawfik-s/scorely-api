package com.shalash.escore.domain;

import static com.shalash.escore.domain.GameTestSamples.*;
import static com.shalash.escore.domain.NewsTestSamples.*;
import static com.shalash.escore.domain.PlayerTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static com.shalash.escore.domain.TransferTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NewsTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(News.class);
        News news1 = getNewsSample1();
        News news2 = new News();
        assertThat(news1).isNotEqualTo(news2);

        news2.setId(news1.getId());
        assertThat(news1).isEqualTo(news2);

        news2 = getNewsSample2();
        assertThat(news1).isNotEqualTo(news2);
    }

    @Test
    void gameTest() {
        News news = getNewsRandomSampleGenerator();
        Game gameBack = getGameRandomSampleGenerator();

        news.addGame(gameBack);
        assertThat(news.getGames()).containsOnly(gameBack);

        news.removeGame(gameBack);
        assertThat(news.getGames()).doesNotContain(gameBack);

        news.games(new HashSet<>(Set.of(gameBack)));
        assertThat(news.getGames()).containsOnly(gameBack);

        news.setGames(new HashSet<>());
        assertThat(news.getGames()).doesNotContain(gameBack);
    }

    @Test
    void teamTest() {
        News news = getNewsRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        news.addTeam(teamBack);
        assertThat(news.getTeams()).containsOnly(teamBack);

        news.removeTeam(teamBack);
        assertThat(news.getTeams()).doesNotContain(teamBack);

        news.teams(new HashSet<>(Set.of(teamBack)));
        assertThat(news.getTeams()).containsOnly(teamBack);

        news.setTeams(new HashSet<>());
        assertThat(news.getTeams()).doesNotContain(teamBack);
    }

    @Test
    void tournamentTest() {
        News news = getNewsRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        news.addTournament(tournamentBack);
        assertThat(news.getTournaments()).containsOnly(tournamentBack);

        news.removeTournament(tournamentBack);
        assertThat(news.getTournaments()).doesNotContain(tournamentBack);

        news.tournaments(new HashSet<>(Set.of(tournamentBack)));
        assertThat(news.getTournaments()).containsOnly(tournamentBack);

        news.setTournaments(new HashSet<>());
        assertThat(news.getTournaments()).doesNotContain(tournamentBack);
    }

    @Test
    void playerTest() {
        News news = getNewsRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        news.addPlayer(playerBack);
        assertThat(news.getPlayers()).containsOnly(playerBack);

        news.removePlayer(playerBack);
        assertThat(news.getPlayers()).doesNotContain(playerBack);

        news.players(new HashSet<>(Set.of(playerBack)));
        assertThat(news.getPlayers()).containsOnly(playerBack);

        news.setPlayers(new HashSet<>());
        assertThat(news.getPlayers()).doesNotContain(playerBack);
    }

    @Test
    void transferTest() {
        News news = getNewsRandomSampleGenerator();
        Transfer transferBack = getTransferRandomSampleGenerator();

        news.addTransfer(transferBack);
        assertThat(news.getTransfers()).containsOnly(transferBack);

        news.removeTransfer(transferBack);
        assertThat(news.getTransfers()).doesNotContain(transferBack);

        news.transfers(new HashSet<>(Set.of(transferBack)));
        assertThat(news.getTransfers()).containsOnly(transferBack);

        news.setTransfers(new HashSet<>());
        assertThat(news.getTransfers()).doesNotContain(transferBack);
    }
}
