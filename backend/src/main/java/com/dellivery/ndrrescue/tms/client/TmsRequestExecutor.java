
package com.dellivery.ndrrescue.tms.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

@Component
public class TmsRequestExecutor {

    private static final int MAX_ATTEMPTS = 3;

    private static final long INITIAL_BACKOFF_MILLIS = 500;

    private final TmsRateLimiter rateLimiter;

    public TmsRequestExecutor(TmsRateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    /**
     * Executes a TMS request with rate limiting and retry handling.
     *
     * Retries:
     * - Network connection failures
     * - HTTP 429 responses
     * - HTTP 5xx server errors
     *
     * @param request operation that performs the HTTP request
     * @param <T>     expected response type
     * @return response returned by the request
     */
    public <T> T execute(Supplier<T> request) {

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {

            rateLimiter.acquire();

            try {

                return request.get();

            } catch (ResourceAccessException exception) {

                if (attempt == MAX_ATTEMPTS) {
                    throw exception;
                }

                waitBeforeRetry(
                        calculateBackoff(attempt),
                        exception
                );

            } catch (RestClientResponseException exception) {

                int statusCode = exception.getStatusCode().value();

                boolean retryable =
                        statusCode == 429 || statusCode >= 500;

                if (!retryable || attempt == MAX_ATTEMPTS) {
                    throw exception;
                }

                long delay = statusCode == 429
                        ? getRetryAfterMillis(exception)
                        : calculateBackoff(attempt);

                waitBeforeRetry(delay, exception);
            }
        }

        throw new IllegalStateException(
                "TMS request failed after all retry attempts"
        );
    }

    /**
     * Calculates exponential backoff.
     *
     * Attempt 1: 500 ms
     * Attempt 2: 1000 ms
     */
    private long calculateBackoff(int attempt) {

        return INITIAL_BACKOFF_MILLIS * (1L << (attempt - 1));
    }

    /**
     * Reads the Retry-After response header.
     *
     * Supports both:
     * - Number of seconds
     * - HTTP date
     */
    private long getRetryAfterMillis(
            RestClientResponseException exception
    ) {

        HttpHeaders headers = exception.getResponseHeaders();

        if (headers == null) {
            return calculateBackoff(1);
        }

        String retryAfter =
                headers.getFirst(HttpHeaders.RETRY_AFTER);

        if (retryAfter == null || retryAfter.isBlank()) {
            return calculateBackoff(1);
        }

        try {

            long seconds = Long.parseLong(retryAfter.trim());

            return Math.max(0, seconds * 1_000);

        } catch (NumberFormatException ignored) {

            try {

                Instant retryTime = ZonedDateTime.parse(
                        retryAfter,
                        DateTimeFormatter.RFC_1123_DATE_TIME
                ).toInstant();

                return Math.max(
                        0,
                        Duration.between(
                                Instant.now(),
                                retryTime
                        ).toMillis()
                );

            } catch (Exception invalidDate) {

                return calculateBackoff(1);
            }
        }
    }

    /**
     * Waits before retrying a failed request.
     */
    private void waitBeforeRetry(
            long delayMillis,
            RuntimeException originalException
    ) {

        try {

            Thread.sleep(delayMillis);

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Interrupted while waiting to retry TMS request",
                    exception
            );
        }
    }
}
