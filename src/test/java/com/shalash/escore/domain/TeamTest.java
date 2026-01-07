package com.shalash.escore.domain;

import static com.shalash.escore.domain.AchievementTestSamples.*;
import static com.shalash.escore.domain.CountryTestSamples.*;
import static com.shalash.escore.domain.GameTestSamples.*;
import static com.shalash.escore.domain.MatchTestSamples.*;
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

class TeamTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Team.class);
        Team team1 = getTeamSample1();
        Team team2 = new Team();
        assertThat(team1).isNotEqualTo(team2);

        team2.setId(team1.getId());
        assertThat(team1).isEqualTo(team2);

        team2 = getTeamSample2();
        assertThat(team1).isNotEqualTo(team2);
    }

    @Test
    void achievementsTest() {
        Team team = getTeamRandomSampleGenerator();
        Achievement achievementBack = getAchievementRandomSampleGenerator();

        team.addAchievements(achievementBack);
        assertThat(team.getAchievements()).containsOnly(achievementBack);
        assertThat(achievementBack.getTeam()).isEqualTo(team);

        team.removeAchievements(achievementBack);
        assertThat(team.getAchievements()).doesNotContain(achievementBack);
        assertThat(achievementBack.getTeam()).isNull();

        team.achievements(new HashSet<>(Set.of(achievementBack)));
        assertThat(team.getAchievements()).containsOnly(achievementBack);
        assertThat(achievementBack.getTeam()).isEqualTo(team);

        team.setAchievements(new HashSet<>());
        assertThat(team.getAchievements()).doesNotContain(achievementBack);
        assertThat(achievementBack.getTeam()).isNull();
    }

    @Test
    void captainTest() {
        Team team = getTeamRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        team.setCaptain(playerBack);
        assertThat(team.getCaptain()).isEqualTo(playerBack);

        team.captain(null);
        assertThat(team.getCaptain()).isNull();
    }

    @Test
    void countryTest() {
        Team team = getTeamRandomSampleGenerator();
        Country countryBack = getCountryRandomSampleGenerator();

        team.setCountry(countryBack);
        assertThat(team.getCountry()).isEqualTo(countryBack);

        team.country(null);
        assertThat(team.getCountry()).isNull();
    }

    @Test
    void tournamentTest() {
        Team team = getTeamRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        team.addTournament(tournamentBack);
        assertThat(team.getTournaments()).containsOnly(tournamentBack);

        team.removeTournament(tournamentBack);
        assertThat(team.getTournaments()).doesNotContain(tournamentBack);

        team.tournaments(new HashSet<>(Set.of(tournamentBack)));
        assertThat(team.getTournaments()).containsOnly(tournamentBack);

        team.setTournaments(new HashSet<>());
        assertThat(team.getTournaments()).doesNotContain(tournamentBack);
    }

    @Test
    void gameTest() {
        Team team = getTeamRandomSampleGenerator();
        Game gameBack = getGameRandomSampleGenerator();

        team.addGame(gameBack);
        assertThat(team.getGames()).containsOnly(gameBack);

        team.removeGame(gameBack);
        assertThat(team.getGames()).doesNotContain(gameBack);

        team.games(new HashSet<>(Set.of(gameBack)));
        assertThat(team.getGames()).containsOnly(gameBack);

        team.setGames(new HashSet<>());
        assertThat(team.getGames()).doesNotContain(gameBack);
    }

    @Test
    void socialLinksTest() {
        Team team = getTeamRandomSampleGenerator();
        SocialLink socialLinkBack = getSocialLinkRandomSampleGenerator();

        team.addSocialLinks(socialLinkBack);
        assertThat(team.getSocialLinks()).containsOnly(socialLinkBack);
        assertThat(socialLinkBack.getTeam()).isEqualTo(team);

        team.removeSocialLinks(socialLinkBack);
        assertThat(team.getSocialLinks()).doesNotContain(socialLinkBack);
        assertThat(socialLinkBack.getTeam()).isNull();

        team.socialLinks(new HashSet<>(Set.of(socialLinkBack)));
        assertThat(team.getSocialLinks()).containsOnly(socialLinkBack);
        assertThat(socialLinkBack.getTeam()).isEqualTo(team);

        team.setSocialLinks(new HashSet<>());
        assertThat(team.getSocialLinks()).doesNotContain(socialLinkBack);
        assertThat(socialLinkBack.getTeam()).isNull();
    }

    @Test
    void matchTest() {
        Team team = getTeamRandomSampleGenerator();
        Match matchBack = getMatchRandomSampleGenerator();

        team.addMatch(matchBack);
        assertThat(team.getMatches()).containsOnly(matchBack);
        assertThat(matchBack.getTeams()).containsOnly(team);

        team.removeMatch(matchBack);
        assertThat(team.getMatches()).doesNotContain(matchBack);
        assertThat(matchBack.getTeams()).doesNotContain(team);

        team.matches(new HashSet<>(Set.of(matchBack)));
        assertThat(team.getMatches()).containsOnly(matchBack);
        assertThat(matchBack.getTeams()).containsOnly(team);

        team.setMatches(new HashSet<>());
        assertThat(team.getMatches()).doesNotContain(matchBack);
        assertThat(matchBack.getTeams()).doesNotContain(team);
    }

    @Test
    void playerTest() {
        Team team = getTeamRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        team.addPlayer(playerBack);
        assertThat(team.getPlayers()).containsOnly(playerBack);
        assertThat(playerBack.getTeams()).containsOnly(team);

        team.removePlayer(playerBack);
        assertThat(team.getPlayers()).doesNotContain(playerBack);
        assertThat(playerBack.getTeams()).doesNotContain(team);

        team.players(new HashSet<>(Set.of(playerBack)));
        assertThat(team.getPlayers()).containsOnly(playerBack);
        assertThat(playerBack.getTeams()).containsOnly(team);

        team.setPlayers(new HashSet<>());
        assertThat(team.getPlayers()).doesNotContain(playerBack);
        assertThat(playerBack.getTeams()).doesNotContain(team);
    }

    @Test
    void newsTest() {
        Team team = getTeamRandomSampleGenerator();
        News newsBack = getNewsRandomSampleGenerator();

        team.addNews(newsBack);
        assertThat(team.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getTeams()).containsOnly(team);

        team.removeNews(newsBack);
        assertThat(team.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getTeams()).doesNotContain(team);

        team.news(new HashSet<>(Set.of(newsBack)));
        assertThat(team.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getTeams()).containsOnly(team);

        team.setNews(new HashSet<>());
        assertThat(team.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getTeams()).doesNotContain(team);
    }
}
