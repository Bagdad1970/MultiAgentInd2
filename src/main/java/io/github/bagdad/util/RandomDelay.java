package io.github.bagdad.util;

import lombok.NoArgsConstructor;

import java.util.Random;

@NoArgsConstructor
public final class RandomDelay {

    private static final Random RANDOM = new Random();

    public static void sleep(long minMs, long maxMs) {
        long delay = minMs + (long) (RANDOM.nextDouble() * (maxMs - minMs + 1));
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}