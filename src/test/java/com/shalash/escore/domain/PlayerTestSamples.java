package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PlayerTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Player getPlayerSample1() {
        return new Player()
            .id(1L)
            .firstName("firstName1")
            .lastName("lastName1")
            .nationality("nationality1")
            .photo("photo1")
            .photoDark("photoDark1")
            .socialLink("socialLink1")
            .mainGame("mainGame1")
            .numberOfAchievements(1)
            .worldRanking(1);
    }

    public static Player getPlayerSample2() {
        return new Player()
            .id(2L)
            .firstName("firstName2")
            .lastName("lastName2")
            .nationality("nationality2")
            .photo("photo2")
            .photoDark("photoDark2")
            .socialLink("socialLink2")
            .mainGame("mainGame2")
            .numberOfAchievements(2)
            .worldRanking(2);
    }

    public static Player getPlayerRandomSampleGenerator() {
        return new Player()
            .id(longCount.incrementAndGet())
            .firstName(UUID.randomUUID().toString())
            .lastName(UUID.randomUUID().toString())
            .nationality(UUID.randomUUID().toString())
            .photo(UUID.randomUUID().toString())
            .photoDark(UUID.randomUUID().toString())
            .socialLink(UUID.randomUUID().toString())
            .mainGame(UUID.randomUUID().toString())
            .numberOfAchievements(intCount.incrementAndGet())
            .worldRanking(intCount.incrementAndGet());
    }
}
