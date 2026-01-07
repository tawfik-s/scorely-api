package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.AvatarIconAsserts.*;
import static com.shalash.escore.domain.AvatarIconTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AvatarIconMapperTest {

    private AvatarIconMapper avatarIconMapper;

    @BeforeEach
    void setUp() {
        avatarIconMapper = new AvatarIconMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAvatarIconSample1();
        var actual = avatarIconMapper.toEntity(avatarIconMapper.toDto(expected));
        assertAvatarIconAllPropertiesEquals(expected, actual);
    }
}
