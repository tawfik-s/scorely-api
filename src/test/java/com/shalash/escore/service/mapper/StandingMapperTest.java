package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.StandingAsserts.*;
import static com.shalash.escore.domain.StandingTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StandingMapperTest {

    private StandingMapper standingMapper;

    @BeforeEach
    void setUp() {
        standingMapper = new StandingMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getStandingSample1();
        var actual = standingMapper.toEntity(standingMapper.toDto(expected));
        assertStandingAllPropertiesEquals(expected, actual);
    }
}
