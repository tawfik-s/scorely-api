package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TeamTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Team getTeamSample1() {
        return new Team()
            .id(1L)
            .name("name1")
            .region("region1")
            .logo("logo1")
            .logoDark("logoDark1")
            .worldRanking(1)
            .numberOfAchievements(1);
    }

    public static Team getTeamSample2() {
        return new Team()
            .id(2L)
            .name("name2")
            .region("region2")
            .logo("logo2")
            .logoDark("logoDark2")
            .worldRanking(2)
            .numberOfAchievements(2);
    }

    public static Team getTeamRandomSampleGenerator() {
        return new Team()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .region(UUID.randomUUID().toString())
            .logo(UUID.randomUUID().toString())
            .logoDark(UUID.randomUUID().toString())
            .worldRanking(intCount.incrementAndGet())
            .numberOfAchievements(intCount.incrementAndGet());
    }
}
