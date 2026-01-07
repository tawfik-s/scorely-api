package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TournamentTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Tournament getTournamentSample1() {
        return new Tournament()
            .id(1L)
            .name("name1")
            .organizer("organizer1")
            .venue("venue1")
            .logo("logo1")
            .logoDark("logoDark1")
            .winningPoints(1)
            .losingPoints(1)
            .drawPoints(1);
    }

    public static Tournament getTournamentSample2() {
        return new Tournament()
            .id(2L)
            .name("name2")
            .organizer("organizer2")
            .venue("venue2")
            .logo("logo2")
            .logoDark("logoDark2")
            .winningPoints(2)
            .losingPoints(2)
            .drawPoints(2);
    }

    public static Tournament getTournamentRandomSampleGenerator() {
        return new Tournament()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .organizer(UUID.randomUUID().toString())
            .venue(UUID.randomUUID().toString())
            .logo(UUID.randomUUID().toString())
            .logoDark(UUID.randomUUID().toString())
            .winningPoints(intCount.incrementAndGet())
            .losingPoints(intCount.incrementAndGet())
            .drawPoints(intCount.incrementAndGet());
    }
}
