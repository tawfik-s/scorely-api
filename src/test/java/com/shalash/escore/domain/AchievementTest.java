package com.shalash.escore.domain;

import static com.shalash.escore.domain.AchievementTestSamples.*;
import static com.shalash.escore.domain.GameTestSamples.*;
import static com.shalash.escore.domain.PlayerTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AchievementTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Achievement.class);
        Achievement achievement1 = getAchievementSample1();
        Achievement achievement2 = new Achievement();
        assertThat(achievement1).isNotEqualTo(achievement2);

        achievement2.setId(achievement1.getId());
        assertThat(achievement1).isEqualTo(achievement2);

        achievement2 = getAchievementSample2();
        assertThat(achievement1).isNotEqualTo(achievement2);
    }

    @Test
    void tournamentTest() {
        Achievement achievement = getAchievementRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        achievement.setTournament(tournamentBack);
        assertThat(achievement.getTournament()).isEqualTo(tournamentBack);

        achievement.tournament(null);
        assertThat(achievement.getTournament()).isNull();
    }

    @Test
    void gameTest() {
        Achievement achievement = getAchievementRandomSampleGenerator();
        Game gameBack = getGameRandomSampleGenerator();

        achievement.setGame(gameBack);
        assertThat(achievement.getGame()).isEqualTo(gameBack);

        achievement.game(null);
        assertThat(achievement.getGame()).isNull();
    }

    @Test
    void playerTest() {
        Achievement achievement = getAchievementRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        achievement.setPlayer(playerBack);
        assertThat(achievement.getPlayer()).isEqualTo(playerBack);

        achievement.player(null);
        assertThat(achievement.getPlayer()).isNull();
    }

    @Test
    void teamTest() {
        Achievement achievement = getAchievementRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        achievement.setTeam(teamBack);
        assertThat(achievement.getTeam()).isEqualTo(teamBack);

        achievement.team(null);
        assertThat(achievement.getTeam()).isNull();
    }
}
