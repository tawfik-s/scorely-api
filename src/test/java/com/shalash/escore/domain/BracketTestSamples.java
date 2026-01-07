package com.shalash.escore.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class BracketTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Bracket getBracketSample1() {
        return new Bracket().id(1L);
    }

    public static Bracket getBracketSample2() {
        return new Bracket().id(2L);
    }

    public static Bracket getBracketRandomSampleGenerator() {
        return new Bracket().id(longCount.incrementAndGet());
    }
}
