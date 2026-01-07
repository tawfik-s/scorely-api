package com.shalash.escore.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SupportTicketTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static SupportTicket getSupportTicketSample1() {
        return new SupportTicket().id(1L).title("title1").email("email1").phone("phone1");
    }

    public static SupportTicket getSupportTicketSample2() {
        return new SupportTicket().id(2L).title("title2").email("email2").phone("phone2");
    }

    public static SupportTicket getSupportTicketRandomSampleGenerator() {
        return new SupportTicket()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString())
            .phone(UUID.randomUUID().toString());
    }
}
