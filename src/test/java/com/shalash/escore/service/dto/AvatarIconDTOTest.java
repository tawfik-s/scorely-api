package com.shalash.escore.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AvatarIconDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AvatarIconDTO.class);
        AvatarIconDTO avatarIconDTO1 = new AvatarIconDTO();
        avatarIconDTO1.setId(1L);
        AvatarIconDTO avatarIconDTO2 = new AvatarIconDTO();
        assertThat(avatarIconDTO1).isNotEqualTo(avatarIconDTO2);
        avatarIconDTO2.setId(avatarIconDTO1.getId());
        assertThat(avatarIconDTO1).isEqualTo(avatarIconDTO2);
        avatarIconDTO2.setId(2L);
        assertThat(avatarIconDTO1).isNotEqualTo(avatarIconDTO2);
        avatarIconDTO1.setId(null);
        assertThat(avatarIconDTO1).isNotEqualTo(avatarIconDTO2);
    }
}
