package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AppSettingsTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static AppSettings getAppSettingsSample1() {
        return new AppSettings().id(1L).twitterUrl("twitterUrl1").instagramUrl("instagramUrl1");
    }

    public static AppSettings getAppSettingsSample2() {
        return new AppSettings().id(2L).twitterUrl("twitterUrl2").instagramUrl("instagramUrl2");
    }

    public static AppSettings getAppSettingsRandomSampleGenerator() {
        return new AppSettings()
            .id(longCount.incrementAndGet())
            .twitterUrl(UUID.randomUUID().toString())
            .instagramUrl(UUID.randomUUID().toString());
    }
}
