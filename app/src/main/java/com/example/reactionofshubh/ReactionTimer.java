package com.example.reactionofshubh;

import android.os.SystemClock;

/**
 * ReactionTimer - A utility class for measuring player reaction times.
 *
 * HOW TIMING WORKS IN ANDROID:
 * We use SystemClock.elapsedRealtime() which counts milliseconds since the
 * device was booted. Unlike System.currentTimeMillis(), this clock is:
 *   - MONOTONIC: It never goes backwards (immune to user changing the clock)
 *   - ACCURATE:  Provides millisecond precision
 *   - RELIABLE:  Includes time spent in deep sleep
 *
 * By recording the timestamp at the exact moment the signal appears, and
 * subtracting it from the timestamp when the player taps, we get the
 * reaction time in milliseconds.
 *
 * Example:
 *   Signal appears at elapsedRealtime = 100,000 ms
 *   Player taps    at elapsedRealtime = 100,350 ms
 *   Reaction time = 100,350 - 100,000 = 350 ms
 */
public class ReactionTimer {

    // The timestamp (in ms since boot) when the signal was shown
    private long signalTime;

    // Whether the timer has been started (signal has appeared)
    private boolean isStarted;

    /**
     * Constructor - creates a timer in the stopped state.
     */
    public ReactionTimer() {
        this.signalTime = 0;
        this.isStarted = false;
    }

    /**
     * Start the timer - call this at the EXACT moment the signal color appears.
     * This records the current system uptime as the reference point.
     */
    public void start() {
        this.signalTime = SystemClock.elapsedRealtime();
        this.isStarted = true;
    }

    /**
     * Calculate how long it took a player to react.
     *
     * @param tapTime The SystemClock.elapsedRealtime() value recorded when the player tapped
     * @return The reaction time in milliseconds, or -1 if the timer wasn't started
     */
    public long getReactionTime(long tapTime) {
        if (!isStarted) {
            return -1; // Timer hasn't been started yet
        }
        return tapTime - signalTime;
    }

    /**
     * Get the current timestamp using the same clock source.
     * Call this when a player taps to record their tap time consistently.
     *
     * @return Current elapsed real time in milliseconds
     */
    public static long now() {
        return SystemClock.elapsedRealtime();
    }

    /**
     * Reset the timer for a new round.
     */
    public void reset() {
        this.signalTime = 0;
        this.isStarted = false;
    }

    /**
     * Check if the timer is currently running (signal has been shown).
     *
     * @return true if start() has been called and reset() has not
     */
    public boolean isRunning() {
        return isStarted;
    }

    /**
     * Format a reaction time nicely for display.
     *
     * @param ms The reaction time in milliseconds
     * @return A formatted string like "350 ms"
     */
    public static String formatTime(long ms) {
        if (ms < 0) {
            return "---";
        }
        return ms + " ms";
    }
}
