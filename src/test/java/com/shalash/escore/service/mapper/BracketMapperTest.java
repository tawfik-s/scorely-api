package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.BracketAsserts.*;
import static com.shalash.escore.domain.BracketTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BracketMapperTest {

    private BracketMapper bracketMapper;

    @BeforeEach
    void setUp() {
        bracketMapper = new BracketMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getBracketSample1();
        var actual = bracketMapper.toEntity(bracketMapper.toDto(expected));
        assertBracketAllPropertiesEquals(expected, actual);
    }
}
