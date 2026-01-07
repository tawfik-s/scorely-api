package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.LineupAsserts.*;
import static com.shalash.escore.domain.LineupTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LineupMapperTest {

    private LineupMapper lineupMapper;

    @BeforeEach
    void setUp() {
        lineupMapper = new LineupMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLineupSample1();
        var actual = lineupMapper.toEntity(lineupMapper.toDto(expected));
        assertLineupAllPropertiesEquals(expected, actual);
    }
}
