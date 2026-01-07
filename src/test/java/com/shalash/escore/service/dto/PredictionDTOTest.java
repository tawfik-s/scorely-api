package com.shalash.escore.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class PredictionDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(PredictionDTO.class);
        PredictionDTO predictionDTO1 = new PredictionDTO();
        predictionDTO1.setId(1L);
        PredictionDTO predictionDTO2 = new PredictionDTO();
        assertThat(predictionDTO1).isNotEqualTo(predictionDTO2);
        predictionDTO2.setId(predictionDTO1.getId());
        assertThat(predictionDTO1).isEqualTo(predictionDTO2);
        predictionDTO2.setId(2L);
        assertThat(predictionDTO1).isNotEqualTo(predictionDTO2);
        predictionDTO1.setId(null);
        assertThat(predictionDTO1).isNotEqualTo(predictionDTO2);
    }
}
