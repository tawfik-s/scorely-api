package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.MatchAsserts.*;
import static com.shalash.escore.domain.MatchTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MatchMapperTest {

    private MatchMapper matchMapper;

    @BeforeEach
    void setUp() {
        matchMapper = new MatchMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getMatchSample1();
        var actual = matchMapper.toEntity(matchMapper.toDto(expected));
        assertMatchAllPropertiesEquals(expected, actual);
    }
}
