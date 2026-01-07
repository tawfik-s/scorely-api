package com.shalash.escore.domain;

import static com.shalash.escore.domain.GameTestSamples.*;
import static com.shalash.escore.domain.PlayerTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static com.shalash.escore.domain.UserFavoriteTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UserFavoriteTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(UserFavorite.class);
        UserFavorite userFavorite1 = getUserFavoriteSample1();
        UserFavorite userFavorite2 = new UserFavorite();
        assertThat(userFavorite1).isNotEqualTo(userFavorite2);

        userFavorite2.setId(userFavorite1.getId());
        assertThat(userFavorite1).isEqualTo(userFavorite2);

        userFavorite2 = getUserFavoriteSample2();
        assertThat(userFavorite1).isNotEqualTo(userFavorite2);
    }

    @Test
    void teamTest() {
        UserFavorite userFavorite = getUserFavoriteRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        userFavorite.setTeam(teamBack);
        assertThat(userFavorite.getTeam()).isEqualTo(teamBack);

        userFavorite.team(null);
        assertThat(userFavorite.getTeam()).isNull();
    }

    @Test
    void playerTest() {
        UserFavorite userFavorite = getUserFavoriteRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        userFavorite.setPlayer(playerBack);
        assertThat(userFavorite.getPlayer()).isEqualTo(playerBack);

        userFavorite.player(null);
        assertThat(userFavorite.getPlayer()).isNull();
    }

    @Test
    void gameTest() {
        UserFavorite userFavorite = getUserFavoriteRandomSampleGenerator();
        Game gameBack = getGameRandomSampleGenerator();

        userFavorite.setGame(gameBack);
        assertThat(userFavorite.getGame()).isEqualTo(gameBack);

        userFavorite.game(null);
        assertThat(userFavorite.getGame()).isNull();
    }

    @Test
    void tournamentTest() {
        UserFavorite userFavorite = getUserFavoriteRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        userFavorite.setTournament(tournamentBack);
        assertThat(userFavorite.getTournament()).isEqualTo(tournamentBack);

        userFavorite.tournament(null);
        assertThat(userFavorite.getTournament()).isNull();
    }
}
