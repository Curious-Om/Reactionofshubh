package com.example.reactionofshubh;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

/**
 * GameView - Manages the visual display and touch detection of the game screen.
 *
 * This class is responsible for:
 *   1. Setting up touch listeners on both player panels
 *   2. Updating colors and text when the game state changes
 *   3. Providing a clean interface between the UI and game logic
 *
 * It acts as a "layout handler" that wraps the XML layout elements
 * and provides game-specific methods like showSignal() and showFalseStart().
 */
public class GameView {

    // ===== References to UI elements =====
    private final FrameLayout leftPanel;     // Player 1's touch area
    private final FrameLayout rightPanel;    // Player 2's touch area
    private final TextView leftLabel;        // "PLAYER 1" label
    private final TextView rightLabel;       // "PLAYER 2" label
    private final TextView leftStatus;       // Status text (time, instructions)
    private final TextView rightStatus;      // Status text (time, instructions)
    private final TextView centerMessage;    // Overlay message in center
    private final Context context;           // Android context for accessing resources

    /**
     * Interface for handling player tap events.
     * GameActivity implements this to receive tap notifications.
     */
    public interface PlayerTapListener {
        /**
         * Called when a player taps their side of the screen.
         * @param player 1 for left side (Player 1), 2 for right side (Player 2)
         */
        void onPlayerTap(int player);
    }

    /**
     * Constructor - takes references to all the UI elements from the layout.
     *
     * @param context      Android context
     * @param leftPanel    Player 1's panel (FrameLayout)
     * @param rightPanel   Player 2's panel (FrameLayout)
     * @param leftLabel    Player 1's name label
     * @param rightLabel   Player 2's name label
     * @param leftStatus   Player 1's status text
     * @param rightStatus  Player 2's status text
     * @param centerMessage Center overlay message
     */
    public GameView(Context context, FrameLayout leftPanel, FrameLayout rightPanel,
                    TextView leftLabel, TextView rightLabel,
                    TextView leftStatus, TextView rightStatus,
                    TextView centerMessage) {
        this.context = context;
        this.leftPanel = leftPanel;
        this.rightPanel = rightPanel;
        this.leftLabel = leftLabel;
        this.rightLabel = rightLabel;
        this.leftStatus = leftStatus;
        this.rightStatus = rightStatus;
        this.centerMessage = centerMessage;
    }

    /**
     * Set up touch listeners that forward taps to the game logic.
     * Only ACTION_DOWN (initial finger touch) events are captured.
     *
     * @param listener The callback to notify when a player taps
     */
    public void setTouchListener(final PlayerTapListener listener) {
        // Player 1 (Left panel) - listen for finger-down events
        leftPanel.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                listener.onPlayerTap(1);
            }
            return true; // Consume the touch event
        });

        // Player 2 (Right panel) - listen for finger-down events
        rightPanel.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                listener.onPlayerTap(2);
            }
            return true; // Consume the touch event
        });
    }

    // ============================================================
    //  VISUAL STATE METHODS - called by GameActivity to update UI
    // ============================================================

    /**
     * Show the initial countdown state.
     * Both panels show their default colors with "Wait..." text.
     *
     * @param roundNumber The current round number to display
     */
    public void showCountdown(int roundNumber) {
        // Set panel colors to neutral player colors
        leftPanel.setBackgroundColor(getColor(R.color.player1_bg));
        rightPanel.setBackgroundColor(getColor(R.color.player2_bg));

        // Show round info in center
        centerMessage.setVisibility(View.VISIBLE);
        centerMessage.setText("Round " + roundNumber + "\nGet Ready!");
        centerMessage.setTextColor(getColor(R.color.white));

        // Player labels
        leftLabel.setTextColor(getColor(R.color.white));
        rightLabel.setTextColor(getColor(R.color.white));

        // Status text
        leftStatus.setText("Wait...");
        rightStatus.setText("Wait...");
        leftStatus.setTextColor(getColor(R.color.white));
        rightStatus.setTextColor(getColor(R.color.white));
    }

    /**
     * Show the waiting state - random delay is in progress.
     * Players must NOT tap during this phase.
     */
    public void showWaiting() {
        centerMessage.setText("Watch for GREEN...");
        leftStatus.setText("Don't tap yet!");
        rightStatus.setText("Don't tap yet!");
    }

    /**
     * Show the GO signal - both panels turn green.
     * This is when players should tap as fast as possible.
     */
    public void showSignal() {
        // Both panels turn signal green
        leftPanel.setBackgroundColor(getColor(R.color.signal_green));
        rightPanel.setBackgroundColor(getColor(R.color.signal_green));

        // Update all text
        centerMessage.setText("TAP NOW!");
        leftStatus.setText("TAP!");
        rightStatus.setText("TAP!");

        // White text on green background for readability
        centerMessage.setTextColor(getColor(R.color.white));
        leftStatus.setTextColor(getColor(R.color.white));
        rightStatus.setTextColor(getColor(R.color.white));
        leftLabel.setTextColor(getColor(R.color.white));
        rightLabel.setTextColor(getColor(R.color.white));
    }

    /**
     * Show that a player has successfully tapped after the signal.
     * Their panel changes color and shows their reaction time.
     *
     * @param player       1 or 2
     * @param reactionTime The player's reaction time in milliseconds
     */
    public void showPlayerTapped(int player, long reactionTime) {
        if (player == 1) {
            leftPanel.setBackgroundColor(getColor(R.color.tapped_color));
            leftStatus.setText(reactionTime + " ms");
            leftStatus.setTextColor(getColor(R.color.black));
            leftLabel.setTextColor(getColor(R.color.black));
        } else {
            rightPanel.setBackgroundColor(getColor(R.color.tapped_color));
            rightStatus.setText(reactionTime + " ms");
            rightStatus.setTextColor(getColor(R.color.black));
            rightLabel.setTextColor(getColor(R.color.black));
        }
    }

    /**
     * Show a false start - the offending player's panel turns red.
     *
     * @param player The player who tapped too early (1 or 2)
     */
    public void showFalseStart(int player) {
        if (player == 1) {
            leftPanel.setBackgroundColor(getColor(R.color.false_start_red));
            leftStatus.setText("TOO EARLY!");
            leftStatus.setTextColor(getColor(R.color.white));
        } else {
            rightPanel.setBackgroundColor(getColor(R.color.false_start_red));
            rightStatus.setText("TOO EARLY!");
            rightStatus.setTextColor(getColor(R.color.white));
        }

        // Show false start message in center
        centerMessage.setText("FALSE START!\nPlayer " + player + " tapped too early!");
    }

    /**
     * Show that the round is complete.
     */
    public void showRoundComplete() {
        centerMessage.setText("Round Complete!");
    }

    /**
     * Show timeout message for a player who didn't tap.
     *
     * @param player The player who didn't respond (1 or 2)
     */
    public void showTimeout(int player) {
        if (player == 1) {
            leftPanel.setBackgroundColor(getColor(R.color.neutral_dark));
            leftStatus.setText("No Response");
            leftStatus.setTextColor(getColor(R.color.white));
        } else {
            rightPanel.setBackgroundColor(getColor(R.color.neutral_dark));
            rightStatus.setText("No Response");
            rightStatus.setTextColor(getColor(R.color.white));
        }
    }

    // ===== Helper method to get colors from resources =====
    private int getColor(int colorResId) {
        return ContextCompat.getColor(context, colorResId);
    }
}
