package com.shalash.escore.domain;

import static com.shalash.escore.domain.NewsTestSamples.*;
import static com.shalash.escore.domain.PlayerTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static com.shalash.escore.domain.TransferTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TransferTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Transfer.class);
        Transfer transfer1 = getTransferSample1();
        Transfer transfer2 = new Transfer();
        assertThat(transfer1).isNotEqualTo(transfer2);

        transfer2.setId(transfer1.getId());
        assertThat(transfer1).isEqualTo(transfer2);

        transfer2 = getTransferSample2();
        assertThat(transfer1).isNotEqualTo(transfer2);
    }

    @Test
    void playerTest() {
        Transfer transfer = getTransferRandomSampleGenerator();
        Player playerBack = getPlayerRandomSampleGenerator();

        transfer.setPlayer(playerBack);
        assertThat(transfer.getPlayer()).isEqualTo(playerBack);

        transfer.player(null);
        assertThat(transfer.getPlayer()).isNull();
    }

    @Test
    void fromTeamTest() {
        Transfer transfer = getTransferRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        transfer.setFromTeam(teamBack);
        assertThat(transfer.getFromTeam()).isEqualTo(teamBack);

        transfer.fromTeam(null);
        assertThat(transfer.getFromTeam()).isNull();
    }

    @Test
    void toTeamTest() {
        Transfer transfer = getTransferRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        transfer.setToTeam(teamBack);
        assertThat(transfer.getToTeam()).isEqualTo(teamBack);

        transfer.toTeam(null);
        assertThat(transfer.getToTeam()).isNull();
    }

    @Test
    void newsTest() {
        Transfer transfer = getTransferRandomSampleGenerator();
        News newsBack = getNewsRandomSampleGenerator();

        transfer.addNews(newsBack);
        assertThat(transfer.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getTransfers()).containsOnly(transfer);

        transfer.removeNews(newsBack);
        assertThat(transfer.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getTransfers()).doesNotContain(transfer);

        transfer.news(new HashSet<>(Set.of(newsBack)));
        assertThat(transfer.getNews()).containsOnly(newsBack);
        assertThat(newsBack.getTransfers()).containsOnly(transfer);

        transfer.setNews(new HashSet<>());
        assertThat(transfer.getNews()).doesNotContain(newsBack);
        assertThat(newsBack.getTransfers()).doesNotContain(transfer);
    }
}
