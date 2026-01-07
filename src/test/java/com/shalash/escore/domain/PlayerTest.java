package com.shalash.escore.domain;

import static com.shalash.escore.domain.AchievementTestSamples.*;
import static com.shalash.escore.domain.CountryTestSamples.*;
import static com.shalash.escore.domain.FavoriteCharacterTestSamples.*;
import static com.shalash.escore.domain.GameTestSamples.*;
import static com.shalash.escore.domain.LineupTestSamples.*;
import static com.shalash.escore.domain.NewsTestSamples.*;
import static com.shalash.escore.domain.PlayerTestSamples.*;
import static com.shalash.escore.domain.SocialLinkTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Player.class);
        Player player1 = getPlayerSample1();
        Player player2 = new Player();
        assertThat(player1).isNotEqualTo(player2);

        player2.setId(player1.getId());
        assertThat(player1).isEqualTo(player2);

        player2 = getPlayerSample2();
        assertThat(player1).isNotEqualTo(player2);
    }

    @Test
    void achievementsTest() {
        Player player = getPlayerRandomSampleGenerator();
        Achievement achievementBack = getAchievementRandomSampleGenerator();

        player.addAchievements(achievementBack);
        assertThat(player.getAchievements()).containsOnly(achievementBack);
        assertThat(achievementBack.getPlayer()).isEqualTo(player);

        player.removeAchievements(achievementBack);
        assertThat(player.getAchievements()).doesNotContain(achievementBack);
        assertThat(achievementBack.getPlayer()).isNull();

        player.achievements(new HashSet<>(Set.of(achievementBack)));
        assertThat(player.getAchievements()).containsOnly(achievementBack);
        assertThat(achievementBack.getPlayer()).isEqualTo(player);

        player.setAchievements(new HashSet<>());
        assertThat(player.getAchievements()).doesNotContain(achievementBack);
        assertThat(achievementBack.getPlayer()).isNull();
    }

    @Test
    void countryTest() {
        Player player = getPlayerRandomSampleGenerator();
        Country countryBack = getCountryRandomSampleGenerator();

        player.setCountry(countryBack);
        assertThat(player.getCountry()).isEqualTo(countryBack);

        player.country(null);
        assertThat(player.getCountry()).isNull();
    }

    @Test
    void teamTest() {
        Player player = getPlayerRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        player.addTeam(teamBack);
        assertThat(player.getTeams()).containsOnly(teamBack);

        player.removeTeam(teamBack);
        assertThat(player.getTeams()).doesNotContain(teamBack);

        player.teams(new HashSet<>(Set.of(teamBack)));
        assertThat(player.getTeams()).containsOnly(teamBack);

        player.setTeams(new HashSet<>());
        assertThat(player.getTeams()).doesNotContain(teamBack);
    }

    @Test
    void gameTest() {
        Player player = getPlayerRandomSampleGenerator();
        Game gameBack = getGameRandomSampleGenerator();

        player.addGame(gameBack);
        assertThat(player.getGames()).containsOnly(gameBack);

        player.removeGame(gameBack);
        assertThat(player.getGames()).doesNotContain(gameBack);

        player.games(new HashSet<>(Set.of(gameBack)));
        assertThat(player.getGames()).containsOnly(gameBack);

        player.setGames(new HashSet<>());
        assertThat(player.getGames()).doesNotContain(gameBack);
    }

    @Test
    void tournamentTest() {
        Player player = getPlayerRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        player.addTournament(tournamentBack);
        assertThat(player.getTournaments()).containsOnly(tournamentBack);

        player.removeTournament(tournamentBack);
        assertThat(player.getTournaments()).doesNotContain(tournamentBack);

        player.tournaments(new HashSet<>(Set.of(tournamentBack)));
        assertThat(player.getTournaments()).containsOnly(tournamentBack);

        player.setTournaments(new HashSet<>());
        assertThat(player.getTournaments()).doesNotContain(tournamentBack);
    }

    @Test
    void socialLinksTest() {
        Player player = getPlayerRandomSampleGenerator();
        SocialLink socialLinkBack = getSocialLinkRandomSampleGenerator();

        player.addSocialLinks(socialLinkBack);
        assertThat(player.getSocialLinks()).containsOnly(socialLinkBack);
        assertThat(socialLinkBack.getPlayer()).isEqualTo(player);

        player.removeSocialLinks(socialLinkBack);
        assertThat(player.getSocialLinks()).doesNotContain(socialLinkBack);
        assertThat(socialLinkBack.getPlayer()).isNull();

        player.socialLinks(new HashSet<>(Set.of(socialLinkBack)));
        assertThat(player.getSocialLinks()).containsOnly(socialLinkBack);
        assertThat(socialLinkBack.getPlayer()).isEqualTo(player);

        player.setSocialLinks(new HashSet<>());
        assertThat(player.getSocialLinks()).doesNotContain(socialLinkBack);
        assertThat(socialLinkBack.getPlayer()).isNull();
    }

    @Test
    void favoriteCharactersTest() {
        Player player = getPlayerRandomSampleGenerator();
        FavoriteCharacter favoriteCharacterBack = getFavoriteCharacterRandomSampleGenerator();

        player.addFavoriteCharacters(favoriteCharacterBack);
        assertThat(player.getFavoriteCharacters()).containsOnly(favoriteCharacterBack);
        assertThat(favoriteCharacterBack.getPlayer()).isEqualTo(player);

        player.removeFavoriteCharacters(favoriteCharacterBack);
        assertThat(player.getFavoriteCharacters()).doesNotContain(favoriteCharacterBack);
        assertThat(favoriteCharacterBack.getPlayer()).isNull();

        player.favoriteCharacters(new HashSet<>(Set.of(favoriteCharacterBack)));
        assertThat(player.getFavoriteCharacters()).containsOnly(favoriteCharacterBack);
        assertThat(favoriteCharacterBack.getPlayer()).isEqualTo(player);

        player.setFavoriteCharacters(new HashSet<>());
        assertThat(player.getFavoriteCharacters()).doesNotContain(favoriteCharacterBack);
        assertThat(favoriteCharacterBack.getPlayer()).isNull();
    }

    @Test
    void newsTest() {
        Player player = getPlayerRandomSampleGenerator();
        News newsBack = getNewsRandomSampleGenerator();

        player.addNews(newsBack);
        assertThat(player.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getPlayers()).containsOnly(player);

        player.removeNews(newsBack);
        assertThat(player.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getPlayers()).doesNotContain(player);

        player.news(new HashSet<>(Set.of(newsBack)));
        assertThat(player.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getPlayers()).containsOnly(player);

        player.setNews(new HashSet<>());
        assertThat(player.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getPlayers()).doesNotContain(player);
    }

    @Test
    void lineupTest() {
        Player player = getPlayerRandomSampleGenerator();
        Lineup lineupBack = getLineupRandomSampleGenerator();

        player.addLineup(lineupBack);
        assertThat(player.getLineups()).containsOnly(lineupBack);
        assertThat(lineupBack.getPlayers()).containsOnly(player);

        player.removeLineup(lineupBack);
        assertThat(player.getLineups()).doesNotContain(lineupBack);
        assertThat(lineupBack.getPlayers()).doesNotContain(player);

        player.lineups(new HashSet<>(Set.of(lineupBack)));
        assertThat(player.getLineups()).containsOnly(lineupBack);
        assertThat(lineupBack.getPlayers()).containsOnly(player);

        player.setLineups(new HashSet<>());
        assertThat(player.getLineups()).doesNotContain(lineupBack);
        assertThat(lineupBack.getPlayers()).doesNotContain(player);
    }
}
