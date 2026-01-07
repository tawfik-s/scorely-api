package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SocialLinkTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static SocialLink getSocialLinkSample1() {
        return new SocialLink().id(1L).name("name1").icon("icon1").url("url1");
    }

    public static SocialLink getSocialLinkSample2() {
        return new SocialLink().id(2L).name("name2").icon("icon2").url("url2");
    }

    public static SocialLink getSocialLinkRandomSampleGenerator() {
        return new SocialLink()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .icon(UUID.randomUUID().toString())
            .url(UUID.randomUUID().toString());
    }
}
