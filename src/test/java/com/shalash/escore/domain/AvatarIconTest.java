package com.shalash.escore.domain;

import static com.shalash.escore.domain.AvatarIconTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AvatarIconTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AvatarIcon.class);
        AvatarIcon avatarIcon1 = getAvatarIconSample1();
        AvatarIcon avatarIcon2 = new AvatarIcon();
        assertThat(avatarIcon1).isNotEqualTo(avatarIcon2);

        avatarIcon2.setId(avatarIcon1.getId());
        assertThat(avatarIcon1).isEqualTo(avatarIcon2);

        avatarIcon2 = getAvatarIconSample2();
        assertThat(avatarIcon1).isNotEqualTo(avatarIcon2);
    }
}
