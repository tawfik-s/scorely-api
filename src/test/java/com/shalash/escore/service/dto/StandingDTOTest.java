package com.shalash.escore.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StandingDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(StandingDTO.class);
        StandingDTO standingDTO1 = new StandingDTO();
        standingDTO1.setId(1L);
        StandingDTO standingDTO2 = new StandingDTO();
        assertThat(standingDTO1).isNotEqualTo(standingDTO2);
        standingDTO2.setId(standingDTO1.getId());
        assertThat(standingDTO1).isEqualTo(standingDTO2);
        standingDTO2.setId(2L);
        assertThat(standingDTO1).isNotEqualTo(standingDTO2);
        standingDTO1.setId(null);
        assertThat(standingDTO1).isNotEqualTo(standingDTO2);
    }
}
