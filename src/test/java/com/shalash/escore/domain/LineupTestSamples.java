package com.shalash.escore.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class LineupTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Lineup getLineupSample1() {
        return new Lineup().id(1L);
    }

    public static Lineup getLineupSample2() {
        return new Lineup().id(2L);
    }

    public static Lineup getLineupRandomSampleGenerator() {
        return new Lineup().id(longCount.incrementAndGet());
    }
}
