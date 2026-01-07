package com.shalash.escore.domain;

import static com.shalash.escore.domain.CountryTestSamples.*;
import static com.shalash.escore.domain.GameTestSamples.*;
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

class TournamentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Tournament.class);
        Tournament tournament1 = getTournamentSample1();
        Tournament tournament2 = new Tournament();
        assertThat(tournament1).isNotEqualTo(tournament2);

        tournament2.setId(tournament1.getId());
        assertThat(tournament1).isEqualTo(tournament2);

        tournament2 = getTournamentSample2();
        assertThat(tournament1).isNotEqualTo(tournament2);
    }

    @Test
    void countryTest() {
        Tournament tournament = getTournamentRandomSampleGenerator();
        Country countryBack = getCountryRandomSampleGenerator();

        tournament.setCountry(countryBack);
        assertThat(tournament.getCountry()).isEqualTo(countryBack);

        tournament.country(null);
        assertThat(tournament.getCountry()).isNull();
    }

    @Test
    void gameTest() {
        Tournament tournament = getTournamentRandomSampleGenerator();
        Game gameBack = getGameRandomSampleGenerator();

        tournament.addGame(gameBack);
        assertThat(tournament.getGames()).containsOnly(gameBack);

        tournament.removeGame(gameBack);
        assertThat(tournament.getGames()).doesNotContain(gameBack);

        tournament.games(new HashSet<>(Set.of(gameBack)));
        assertThat(tournament.getGames()).containsOnly(gameBack);

        tournament.setGames(new HashSet<>());
        assertThat(tournament.getGames()).doesNotContain(gameBack);
    }

    @Test
    void socialLinksTest() {
        Tournament tournament = getTournamentRandomSampleGenerator();
        SocialLink socialLinkBack = getSocialLinkRandomSampleGenerator();

        tournament.addSocialLinks(socialLinkBack);
        assertThat(tournament.getSocialLinks()).containsOnly(socialLinkBack);
        assertThat(socialLinkBack.getTournament()).isEqualTo(tournament);

        tournament.removeSocialLinks(socialLinkBack);
        assertThat(tournament.getSocialLinks()).doesNotContain(socialLinkBack);
        assertThat(socialLinkBack.getTournament()).isNull();

        tournament.socialLinks(new HashSet<>(Set.of(socialLinkBack)));
        assertThat(tournament.getSocialLinks()).containsOnly(socialLinkBack);
        assertThat(socialLinkBack.getTournament()).isEqualTo(tournament);

        tournament.setSocialLinks(new HashSet<>());
        assertThat(tournament.getSocialLinks()).doesNotContain(socialLinkBack);
        assertThat(socialLinkBack.getTournament()).isNull();
    }

    @Test
    void teamTest() {
        Tournament tournament = getTournamentRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        tournament.addTeam(teamBack);
        assertThat(tournament.getTeams()).containsOnly(teamBack);
        assertThat(teamBack.getTournaments()).containsOnly(tournament);

        tournament.removeTeam(teamBack);
        assertThat(tournament.getTeams()).doesNotContain(teamBack);
        assertThat(teamBack.getTournaments()).doesNotContain(tournament);

        tournament.teams(new HashSet<>(Set.of(teamBack)));
        assertThat(tournament.getTeams()).containsOnly(teamBack);
        assertThat(teamBack.getTournaments()).containsOnly(tournament);

        tournament.setTeams(new HashSet<>());
        assertThat(tournament.getTeams()).doesNotContain(teamBack);
        assertThat(teamBack.getTournaments()).doesNotContain(tournament);
    }

    @Test
    void playerTest() {
        Tournament tournament = getTournamentRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        tournament.addPlayer(playerBack);
        assertThat(tournament.getPlayers()).containsOnly(playerBack);
        assertThat(playerBack.getTournaments()).containsOnly(tournament);

        tournament.removePlayer(playerBack);
        assertThat(tournament.getPlayers()).doesNotContain(playerBack);
        assertThat(playerBack.getTournaments()).doesNotContain(tournament);

        tournament.players(new HashSet<>(Set.of(playerBack)));
        assertThat(tournament.getPlayers()).containsOnly(playerBack);
        assertThat(playerBack.getTournaments()).containsOnly(tournament);

        tournament.setPlayers(new HashSet<>());
        assertThat(tournament.getPlayers()).doesNotContain(playerBack);
        assertThat(playerBack.getTournaments()).doesNotContain(tournament);
    }

    @Test
    void newsTest() {
        Tournament tournament = getTournamentRandomSampleGenerator();
        News newsBack = getNewsRandomSampleGenerator();

        tournament.addNews(newsBack);
        assertThat(tournament.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getTournaments()).containsOnly(tournament);

        tournament.removeNews(newsBack);
        assertThat(tournament.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getTournaments()).doesNotContain(tournament);

        tournament.news(new HashSet<>(Set.of(newsBack)));
        assertThat(tournament.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getTournaments()).containsOnly(tournament);

        tournament.setNews(new HashSet<>());
        assertThat(tournament.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getTournaments()).doesNotContain(tournament);
    }
}
