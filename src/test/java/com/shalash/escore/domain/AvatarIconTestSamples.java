package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AvatarIconTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static AvatarIcon getAvatarIconSample1() {
        return new AvatarIcon().id(1L).name("name1").icon("icon1");
    }

    public static AvatarIcon getAvatarIconSample2() {
        return new AvatarIcon().id(2L).name("name2").icon("icon2");
    }

    public static AvatarIcon getAvatarIconRandomSampleGenerator() {
        return new AvatarIcon().id(longCount.incrementAndGet()).name(UUID.randomUUID().toString()).icon(UUID.randomUUID().toString());
    }
}
