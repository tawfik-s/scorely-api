package com.shalash.escore.domain;

import static com.shalash.escore.domain.PlayerTestSamples.*;
import static com.shalash.escore.domain.SocialLinkTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TournamentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SocialLinkTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SocialLink.class);
        SocialLink socialLink1 = getSocialLinkSample1();
        SocialLink socialLink2 = new SocialLink();
        assertThat(socialLink1).isNotEqualTo(socialLink2);

        socialLink2.setId(socialLink1.getId());
        assertThat(socialLink1).isEqualTo(socialLink2);

        socialLink2 = getSocialLinkSample2();
        assertThat(socialLink1).isNotEqualTo(socialLink2);
    }

    @Test
    void playerTest() {
        SocialLink socialLink = getSocialLinkRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        socialLink.setPlayer(playerBack);
        assertThat(socialLink.getPlayer()).isEqualTo(playerBack);

        socialLink.player(null);
        assertThat(socialLink.getPlayer()).isNull();
    }

    @Test
    void teamTest() {
        SocialLink socialLink = getSocialLinkRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        socialLink.setTeam(teamBack);
        assertThat(socialLink.getTeam()).isEqualTo(teamBack);

        socialLink.team(null);
        assertThat(socialLink.getTeam()).isNull();
    }

    @Test
    void tournamentTest() {
        SocialLink socialLink = getSocialLinkRandomSampleGenerator();
        Tournament tournamentBack = getTournamentRandomSampleGenerator();

        socialLink.setTournament(tournamentBack);
        assertThat(socialLink.getTournament()).isEqualTo(tournamentBack);

        socialLink.tournament(null);
        assertThat(socialLink.getTournament()).isNull();
    }
}
