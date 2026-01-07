package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.FavoriteCharacterAsserts.*;
import static com.shalash.escore.domain.FavoriteCharacterTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FavoriteCharacterMapperTest {

    private FavoriteCharacterMapper favoriteCharacterMapper;

    @BeforeEach
    void setUp() {
        favoriteCharacterMapper = new FavoriteCharacterMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getFavoriteCharacterSample1();
        var actual = favoriteCharacterMapper.toEntity(favoriteCharacterMapper.toDto(expected));
        assertFavoriteCharacterAllPropertiesEquals(expected, actual);
    }
}
