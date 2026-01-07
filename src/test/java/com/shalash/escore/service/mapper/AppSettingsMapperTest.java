package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.AppSettingsAsserts.*;
import static com.shalash.escore.domain.AppSettingsTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppSettingsMapperTest {

    private AppSettingsMapper appSettingsMapper;

    @BeforeEach
    void setUp() {
        appSettingsMapper = new AppSettingsMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAppSettingsSample1();
        var actual = appSettingsMapper.toEntity(appSettingsMapper.toDto(expected));
        assertAppSettingsAllPropertiesEquals(expected, actual);
    }
}
