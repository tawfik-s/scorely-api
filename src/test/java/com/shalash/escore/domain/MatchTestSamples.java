package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class MatchTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Match getMatchSample1() {
        return new Match()
            .id(1L)
            .matchTime("matchTime1")
            .seriesFormat("seriesFormat1")
            .player1Score(1)
            .player2Score(1)
            .venue("venue1")
            .streamUrl("streamUrl1")
            .vodUrl("vodUrl1")
            .stage("stage1");
    }

    public static Match getMatchSample2() {
        return new Match()
            .id(2L)
            .matchTime("matchTime2")
            .seriesFormat("seriesFormat2")
            .player1Score(2)
            .player2Score(2)
            .venue("venue2")
            .streamUrl("streamUrl2")
            .vodUrl("vodUrl2")
            .stage("stage2");
    }

    public static Match getMatchRandomSampleGenerator() {
        return new Match()
            .id(longCount.incrementAndGet())
            .matchTime(UUID.randomUUID().toString())
            .seriesFormat(UUID.randomUUID().toString())
            .player1Score(intCount.incrementAndGet())
            .player2Score(intCount.incrementAndGet())
            .venue(UUID.randomUUID().toString())
            .streamUrl(UUID.randomUUID().toString())
            .vodUrl(UUID.randomUUID().toString())
            .stage(UUID.randomUUID().toString());
    }
}
