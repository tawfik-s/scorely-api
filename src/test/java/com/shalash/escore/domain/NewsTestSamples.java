package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class NewsTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static News getNewsSample1() {
        return new News()
            .id(1L)
            .title("title1")
            .summary("summary1")
            .videoUrl("videoUrl1")
            .authorName("authorName1")
            .authorPicture("authorPicture1")
            .authorProfile("authorProfile1")
            .externalUrl("externalUrl1");
    }

    public static News getNewsSample2() {
        return new News()
            .id(2L)
            .title("title2")
            .summary("summary2")
            .videoUrl("videoUrl2")
            .authorName("authorName2")
            .authorPicture("authorPicture2")
            .authorProfile("authorProfile2")
            .externalUrl("externalUrl2");
    }

    public static News getNewsRandomSampleGenerator() {
        return new News()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .summary(UUID.randomUUID().toString())
            .videoUrl(UUID.randomUUID().toString())
            .authorName(UUID.randomUUID().toString())
            .authorPicture(UUID.randomUUID().toString())
            .authorProfile(UUID.randomUUID().toString())
            .externalUrl(UUID.randomUUID().toString());
    }
}
