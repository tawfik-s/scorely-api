package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class UserFavoriteTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static UserFavorite getUserFavoriteSample1() {
        return new UserFavorite().id(1L).entityId(1L).entityType("entityType1");
    }

    public static UserFavorite getUserFavoriteSample2() {
        return new UserFavorite().id(2L).entityId(2L).entityType("entityType2");
    }

    public static UserFavorite getUserFavoriteRandomSampleGenerator() {
        return new UserFavorite()
            .id(longCount.incrementAndGet())
            .entityId(longCount.incrementAndGet())
            .entityType(UUID.randomUUID().toString());
    }
}
