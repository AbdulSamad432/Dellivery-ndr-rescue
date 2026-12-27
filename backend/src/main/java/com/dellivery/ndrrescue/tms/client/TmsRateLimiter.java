
package com.dellivery.ndrrescue.tms.client;

import org.springframework.stereotype.Component;

@Component
public class TmsRateLimiter {

    private static final long MINIMUM_INTERVAL_MILLIS = 2_100;

    private long nextAllowedRequestTime = 0;

    /**
     * Ensures that TMS requests are spaced at least
     * 2.1 seconds apart.
     *
     * The synchronized keyword ensures that multiple
     * application threads cannot bypass the rate limit.
     */
    public synchronized void acquire() {

        long currentTime = System.currentTimeMillis();

        long waitTime = nextAllowedRequestTime - currentTime;

        if (waitTime > 0) {
            try {
                Thread.sleep(waitTime);
            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                throw new IllegalStateException(
                        "Interrupted while waiting for TMS rate limiter",
                        exception
                );
            }
        }

        nextAllowedRequestTime =
                System.currentTimeMillis() + MINIMUM_INTERVAL_MILLIS;
    }
}
