package com.shalash.escore.domain;

import static com.shalash.escore.domain.MatchTestSamples.*;
import static com.shalash.escore.domain.PredictionTestSamples.*;
import static com.shalash.escore.domain.TeamTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PredictionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Prediction.class);
        Prediction prediction1 = getPredictionSample1();
        Prediction prediction2 = new Prediction();
        assertThat(prediction1).isNotEqualTo(prediction2);

        prediction2.setId(prediction1.getId());
        assertThat(prediction1).isEqualTo(prediction2);

        prediction2 = getPredictionSample2();
        assertThat(prediction1).isNotEqualTo(prediction2);
    }

    @Test
    void matchTest() {
        Prediction prediction = getPredictionRandomSampleGenerator();
        Match matchBack = getMatchRandomSampleGenerator();

        prediction.setMatch(matchBack);
        assertThat(prediction.getMatch()).isEqualTo(matchBack);

        prediction.match(null);
        assertThat(prediction.getMatch()).isNull();
    }

    @Test
    void teamTest() {
        Prediction prediction = getPredictionRandomSampleGenerator();
        Team teamBack = getTeamRandomSampleGenerator();

        prediction.setTeam(teamBack);
        assertThat(prediction.getTeam()).isEqualTo(teamBack);

        prediction.team(null);
        assertThat(prediction.getTeam()).isNull();
    }
}
