package com.shalash.escore.service.mapper;

import static com.shalash.escore.domain.UserFavoriteAsserts.*;
import static com.shalash.escore.domain.UserFavoriteTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserFavoriteMapperTest {

    private UserFavoriteMapper userFavoriteMapper;

    @BeforeEach
    void setUp() {
        userFavoriteMapper = new UserFavoriteMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getUserFavoriteSample1();
        var actual = userFavoriteMapper.toEntity(userFavoriteMapper.toDto(expected));
        assertUserFavoriteAllPropertiesEquals(expected, actual);
    }
}
