package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class FavoriteCharacterTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static FavoriteCharacter getFavoriteCharacterSample1() {
        return new FavoriteCharacter().id(1L).name("name1").icon("icon1").gameName("gameName1");
    }

    public static FavoriteCharacter getFavoriteCharacterSample2() {
        return new FavoriteCharacter().id(2L).name("name2").icon("icon2").gameName("gameName2");
    }

    public static FavoriteCharacter getFavoriteCharacterRandomSampleGenerator() {
        return new FavoriteCharacter()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .icon(UUID.randomUUID().toString())
            .gameName(UUID.randomUUID().toString());
    }
}
