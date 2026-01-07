package com.shalash.escore.domain;

import static com.shalash.escore.domain.AppSettingsTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.shalash.escore.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AppSettingsTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AppSettings.class);
        AppSettings appSettings1 = getAppSettingsSample1();
        AppSettings appSettings2 = new AppSettings();
        assertThat(appSettings1).isNotEqualTo(appSettings2);

        appSettings2.setId(appSettings1.getId());
        assertThat(appSettings1).isEqualTo(appSettings2);

        appSettings2 = getAppSettingsSample2();
        assertThat(appSettings1).isNotEqualTo(appSettings2);
    }
}
