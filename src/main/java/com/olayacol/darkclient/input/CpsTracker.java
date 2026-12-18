package com.olayacol.darkclient.input;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsTracker {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();

    public static void recordLeft() {
        long now = System.currentTimeMillis();
        synchronized (LEFT_CLICKS) {
            LEFT_CLICKS.addLast(now);
            prune(LEFT_CLICKS, now);
        }
    }

    public static void recordRight() {
        long now = System.currentTimeMillis();
        synchronized (RIGHT_CLICKS) {
            RIGHT_CLICKS.addLast(now);
            prune(RIGHT_CLICKS, now);
        }
    }

    public static int getLeftCps() {
        long now = System.currentTimeMillis();
        synchronized (LEFT_CLICKS) {
            prune(LEFT_CLICKS, now);
            return LEFT_CLICKS.size();
        }
    }

    public static int getRightCps() {
        long now = System.currentTimeMillis();
        synchronized (RIGHT_CLICKS) {
            prune(RIGHT_CLICKS, now);
            return RIGHT_CLICKS.size();
        }
    }

    private static void prune(Deque<Long> queue, long now) {
        while (!queue.isEmpty() && now - queue.peekFirst() > 1000L) {
            queue.pollFirst();
        }
    }
}
