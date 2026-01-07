package com.shalash.escore.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BracketDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(BracketDTO.class);
        BracketDTO bracketDTO1 = new BracketDTO();
        bracketDTO1.setId(1L);
        BracketDTO bracketDTO2 = new BracketDTO();
        assertThat(bracketDTO1).isNotEqualTo(bracketDTO2);
        bracketDTO2.setId(bracketDTO1.getId());
        assertThat(bracketDTO1).isEqualTo(bracketDTO2);
        bracketDTO2.setId(2L);
        assertThat(bracketDTO1).isNotEqualTo(bracketDTO2);
        bracketDTO1.setId(null);
        assertThat(bracketDTO1).isNotEqualTo(bracketDTO2);
    }
}
