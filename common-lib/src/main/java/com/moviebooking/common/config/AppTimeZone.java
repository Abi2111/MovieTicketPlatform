package com.moviebooking.common.config;

import java.util.TimeZone;

/**
 * All show times / seat-hold expiries are LocalDateTime in ONE business timezone (theaters are in India => IST),
 * independent of where the server runs (EC2 is UTC by default). Override with env APP_TIMEZONE.
 */
public final class AppTimeZone {
    private AppTimeZone() {}

    public static void apply() {
        String id = System.getenv().getOrDefault("APP_TIMEZONE", "Asia/Kolkata");
        TimeZone.setDefault(TimeZone.getTimeZone(id));
    }
}
