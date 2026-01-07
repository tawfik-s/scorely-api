package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.NewsAsserts.*;
import static com.shalash.escore.domain.NewsTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NewsMapperTest {

    private NewsMapper newsMapper;

    @BeforeEach
    void setUp() {
        newsMapper = new NewsMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getNewsSample1();
        var actual = newsMapper.toEntity(newsMapper.toDto(expected));
        assertNewsAllPropertiesEquals(expected, actual);
    }
}
