package com.shalash.escore.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class StandingTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Standing getStandingSample1() {
        return new Standing().id(1L).wins(1).losses(1).draws(1).points(1).position(1);
    }

    public static Standing getStandingSample2() {
        return new Standing().id(2L).wins(2).losses(2).draws(2).points(2).position(2);
    }

    public static Standing getStandingRandomSampleGenerator() {
        return new Standing()
            .id(longCount.incrementAndGet())
            .wins(intCount.incrementAndGet())
            .losses(intCount.incrementAndGet())
            .draws(intCount.incrementAndGet())
            .points(intCount.incrementAndGet())
            .position(intCount.incrementAndGet());
    }
}
