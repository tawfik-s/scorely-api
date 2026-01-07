package com.shalash.escore.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class PredictionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Prediction getPredictionSample1() {
        return new Prediction().id(1L);
    }

    public static Prediction getPredictionSample2() {
        return new Prediction().id(2L);
    }

    public static Prediction getPredictionRandomSampleGenerator() {
        return new Prediction().id(longCount.incrementAndGet());
    }
}
