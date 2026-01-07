package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.PredictionAsserts.*;
import static com.shalash.escore.domain.PredictionTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PredictionMapperTest {

    private PredictionMapper predictionMapper;

    @BeforeEach
    void setUp() {
        predictionMapper = new PredictionMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getPredictionSample1();
        var actual = predictionMapper.toEntity(predictionMapper.toDto(expected));
        assertPredictionAllPropertiesEquals(expected, actual);
    }
}
