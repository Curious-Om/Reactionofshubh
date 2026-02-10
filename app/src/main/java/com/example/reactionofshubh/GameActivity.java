package com.example.reactionofshubh;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.util.Random;

/**
 * GameActivity - Controls the main game flow for each round.
 *
 * GAME FLOW:
 *   1. COUNTDOWN: Shows "Get Ready!" for 1.5 seconds
 *   2. WAITING:   Random delay (2-5 seconds) - tapping here = FALSE START
 *   3. SIGNAL:    Screen turns GREEN - players tap as fast as possible
 *   4. FINISHED:  Both players tapped (or false start) - go to results
 *
 * This activity uses GameView for visual updates and ReactionTimer for
 * accurate millisecond timing. Results are passed to ResultActivity.
 */
public class GameActivity extends AppCompatActivity implements GameView.PlayerTapListener {

    // ===== Game States =====
    // These represent the phases of a single round
    private enum GameState {
        COUNTDOWN,   // Brief "Get Ready" display (1.5s)
        WAITING,     // Random delay - DO NOT TAP (2-5s)
        SIGNAL,      // GREEN! Tap now! Measuring reaction time
        FINISHED     // Round over - showing results or transitioning
    }

    // ===== Game Components =====
    private GameState currentState = GameState.COUNTDOWN;
    private GameView gameView;           // Handles visual updates
    private ReactionTimer reactionTimer; // Handles timing logic
    private Handler handler;             // For scheduling delayed actions
    private Random random;               // For generating random delays
    private Vibrator vibrator;           // For haptic feedback

    // ===== Player Data =====
    private long player1TapTime = -1;    // -1 means hasn't tapped yet
    private long player2TapTime = -1;
    private boolean player1FalseStart = false;
    private boolean player2FalseStart = false;

    // ===== Score Tracking (persists across rounds) =====
    private int player1Score = 0;
    private int player2Score = 0;
    private int roundNumber = 1;
    private long bestTime = Long.MAX_VALUE;  // Best reaction time ever

    // ===== Constants =====
    private static final int COUNTDOWN_DELAY_MS = 1500;  // "Get Ready" duration
    private static final int MIN_RANDOM_DELAY_MS = 2000;  // Minimum wait time
    private static final int MAX_RANDOM_DELAY_MS = 5000;  // Maximum wait time
    private static final int FALSE_START_DISPLAY_MS = 2000; // How long to show false start
    private static final int ROUND_COMPLETE_DELAY_MS = 1500; // Delay before results
    private static final int TIMEOUT_MS = 10000;  // Max wait after signal (10s)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Make the game screen fully immersive (hide status bar and nav bar)
        makeFullScreen();

        setContentView(R.layout.activity_game);

        // Initialize game components
        reactionTimer = new ReactionTimer();
        handler = new Handler(Looper.getMainLooper());
        random = new Random();
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        // Retrieve score data from the intent (for multi-round support)
        Intent intent = getIntent();
        player1Score = intent.getIntExtra("player1Score", 0);
        player2Score = intent.getIntExtra("player2Score", 0);
        roundNumber = intent.getIntExtra("roundNumber", 1);
        bestTime = intent.getLongExtra("bestTime", Long.MAX_VALUE);

        // Set up the GameView with all UI elements from the layout
        initializeGameView();

        // Begin the game sequence
        startGameSequence();
    }

    /**
     * Make the activity full-screen for an immersive experience.
     * Hides the status bar and navigation bar.
     */
    private void makeFullScreen() {
        // Tell the window to extend behind system bars
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        // Keep the screen on during the game
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // Hide system bars (status bar + navigation bar)
        View decorView = getWindow().getDecorView();
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(getWindow(), decorView);
        controller.hide(WindowInsetsCompat.Type.systemBars());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

    /**
     * Find all UI elements and create the GameView helper.
     */
    private void initializeGameView() {
        // Find all views from the layout XML
        FrameLayout leftPanel = findViewById(R.id.leftPanel);
        FrameLayout rightPanel = findViewById(R.id.rightPanel);
        TextView leftLabel = findViewById(R.id.leftLabel);
        TextView rightLabel = findViewById(R.id.rightLabel);
        TextView leftStatus = findViewById(R.id.leftStatus);
        TextView rightStatus = findViewById(R.id.rightStatus);
        TextView centerMessage = findViewById(R.id.centerMessage);

        // Create the GameView and set up touch handling
        gameView = new GameView(this, leftPanel, rightPanel,
                leftLabel, rightLabel, leftStatus, rightStatus, centerMessage);

        // Register this activity as the tap listener
        // (this class implements GameView.PlayerTapListener)
        gameView.setTouchListener(this);
    }

    // ================================================================
    //  GAME SEQUENCE - The main flow of a round
    // ================================================================

    /**
     * Start the game sequence:
     * 1. Show countdown → 2. Random wait → 3. Signal
     */
    private void startGameSequence() {
        currentState = GameState.COUNTDOWN;

        // Step 1: Show "Get Ready!" with round number
        gameView.showCountdown(roundNumber);

        // Step 2: After countdown delay, enter waiting phase
        handler.postDelayed(() -> {
            currentState = GameState.WAITING;
            gameView.showWaiting();

            // Step 3: After random delay, show the signal
            int randomDelay = MIN_RANDOM_DELAY_MS
                    + random.nextInt(MAX_RANDOM_DELAY_MS - MIN_RANDOM_DELAY_MS + 1);

            handler.postDelayed(() -> {
                // Only show signal if we're still in WAITING state
                // (might have changed due to false start)
                if (currentState == GameState.WAITING) {
                    showSignal();
                }
            }, randomDelay);

        }, COUNTDOWN_DELAY_MS);
    }

    /**
     * Show the GO signal - both panels turn green.
     * This is the critical moment where we start the timer.
     */
    private void showSignal() {
        currentState = GameState.SIGNAL;

        // START THE TIMER at the exact moment the color changes
        // This is the reference point for measuring reaction times
        reactionTimer.start();

        // Update the visual display
        gameView.showSignal();

        // Vibrate the device as an additional signal (50ms buzz)
        vibrateDevice(50);

        // Set a timeout - if a player doesn't tap within 10 seconds,
        // we end the round anyway
        handler.postDelayed(() -> {
            if (currentState == GameState.SIGNAL) {
                handleTimeout();
            }
        }, TIMEOUT_MS);
    }

    // ================================================================
    //  TOUCH HANDLING - Called by GameView when a player taps
    // ================================================================

    /**
     * Called by GameView when a player taps their side.
     * This is the implementation of GameView.PlayerTapListener.
     *
     * @param player 1 for Player 1 (left), 2 for Player 2 (right)
     */
    @Override
    public void onPlayerTap(int player) {
        switch (currentState) {
            case COUNTDOWN:
                // Ignore taps during the countdown phase
                break;

            case WAITING:
                // FALSE START! Player tapped before the green signal
                handleFalseStart(player);
                break;

            case SIGNAL:
                // VALID TAP! Record the reaction time
                handleValidTap(player);
                break;

            case FINISHED:
                // Round is over, ignore additional taps
                break;
        }
    }

    /**
     * Handle a false start - player tapped before the signal appeared.
     * The offending player automatically loses this round.
     *
     * @param player The player who committed the false start
     */
    private void handleFalseStart(int player) {
        // Cancel all pending callbacks (stop the signal from appearing)
        handler.removeCallbacksAndMessages(null);

        // Mark the false start
        if (player == 1) {
            player1FalseStart = true;
        } else {
            player2FalseStart = true;
        }

        // Update the display
        gameView.showFalseStart(player);
        currentState = GameState.FINISHED;

        // Vibrate with an error pattern (two short buzzes)
        long[] errorPattern = {0, 100, 100, 100};
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(errorPattern, -1);
        }

        // Navigate to results after a short delay
        handler.postDelayed(this::goToResults, FALSE_START_DISPLAY_MS);
    }

    /**
     * Handle a valid tap after the signal is shown.
     * Records the exact tap time and checks if both players are done.
     *
     * @param player The player who tapped (1 or 2)
     */
    private void handleValidTap(int player) {
        // Record the EXACT tap time using ReactionTimer's consistent clock
        long tapTime = ReactionTimer.now();

        if (player == 1 && player1TapTime == -1) {
            // Player 1's first valid tap
            player1TapTime = tapTime;
            long reaction = reactionTimer.getReactionTime(tapTime);
            gameView.showPlayerTapped(1, reaction);

        } else if (player == 2 && player2TapTime == -1) {
            // Player 2's first valid tap
            player2TapTime = tapTime;
            long reaction = reactionTimer.getReactionTime(tapTime);
            gameView.showPlayerTapped(2, reaction);
        }

        // Check if BOTH players have now tapped
        if (player1TapTime != -1 && player2TapTime != -1) {
            // Both players are done - round complete!
            currentState = GameState.FINISHED;
            handler.removeCallbacksAndMessages(null); // Cancel timeout
            gameView.showRoundComplete();

            // Navigate to results after a brief pause
            handler.postDelayed(this::goToResults, ROUND_COMPLETE_DELAY_MS);
        }
    }

    /**
     * Handle the timeout case - one or both players didn't tap within 10 seconds.
     */
    private void handleTimeout() {
        currentState = GameState.FINISHED;

        // Mark non-tapping players
        if (player1TapTime == -1) {
            gameView.showTimeout(1);
        }
        if (player2TapTime == -1) {
            gameView.showTimeout(2);
        }

        // Go to results
        handler.postDelayed(this::goToResults, ROUND_COMPLETE_DELAY_MS);
    }

    // ================================================================
    //  NAVIGATION - Moving to the results screen
    // ================================================================

    /**
     * Navigate to ResultActivity with all the round data.
     *
     * Time encoding in the intent:
     *   -1 = false start
     *   -2 = no response (timeout / didn't tap)
     *   positive number = reaction time in milliseconds
     */
    private void goToResults() {
        Intent intent = new Intent(this, ResultActivity.class);

        // Calculate reaction times with special values for edge cases
        long p1Time, p2Time;

        if (player1FalseStart) {
            p1Time = -1;  // False start marker
        } else if (player1TapTime == -1) {
            p1Time = -2;  // No response marker
        } else {
            p1Time = reactionTimer.getReactionTime(player1TapTime);
        }

        if (player2FalseStart) {
            p2Time = -1;  // False start marker
        } else if (player2TapTime == -1) {
            p2Time = -2;  // No response marker
        } else {
            p2Time = reactionTimer.getReactionTime(player2TapTime);
        }

        // Pack all data into the intent for ResultActivity
        intent.putExtra("player1Time", p1Time);
        intent.putExtra("player2Time", p2Time);
        intent.putExtra("player1Score", player1Score);
        intent.putExtra("player2Score", player2Score);
        intent.putExtra("roundNumber", roundNumber);
        intent.putExtra("bestTime", bestTime);

        startActivity(intent);
        finish(); // Close GameActivity so back button won't return here
    }

    // ================================================================
    //  UTILITY METHODS
    // ================================================================

    /**
     * Vibrate the device for the specified duration.
     *
     * @param durationMs Vibration duration in milliseconds
     */
    private void vibrateDevice(long durationMs) {
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(durationMs);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // IMPORTANT: Remove all pending callbacks to prevent memory leaks
        // and avoid callbacks firing after the activity is destroyed
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onBackPressed() {
        // Clean up when user presses back during a game
        handler.removeCallbacksAndMessages(null);
        super.onBackPressed();
    }
}
