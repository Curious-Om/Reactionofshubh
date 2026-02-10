package com.example.reactionofshubh;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * ResultActivity - Displays the results after each round.
 *
 * Shows:
 *   - Each player's reaction time (or false start / no response message)
 *   - Highlights the winner
 *   - Running score across rounds
 *   - Best reaction time ever recorded
 *   - Buttons to play again or return to main menu
 *
 * Time encoding from GameActivity:
 *   -1 = false start (player tapped before signal)
 *   -2 = no response (player didn't tap within timeout)
 *   positive = reaction time in milliseconds
 */
public class ResultActivity extends AppCompatActivity {

    // SharedPreferences key for storing the all-time best reaction time
    private static final String PREFS_NAME = "ReactionGamePrefs";
    private static final String KEY_BEST_TIME = "bestTime";

    // ===== Data from the round =====
    private long player1Time;
    private long player2Time;
    private int player1Score;
    private int player2Score;
    private int roundNumber;
    private long bestTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Retrieve all round data from the intent
        Intent intent = getIntent();
        player1Time = intent.getLongExtra("player1Time", -2);
        player2Time = intent.getLongExtra("player2Time", -2);
        player1Score = intent.getIntExtra("player1Score", 0);
        player2Score = intent.getIntExtra("player2Score", 0);
        roundNumber = intent.getIntExtra("roundNumber", 1);
        bestTime = intent.getLongExtra("bestTime", Long.MAX_VALUE);

        // Load saved best time from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        long savedBest = prefs.getLong(KEY_BEST_TIME, Long.MAX_VALUE);
        if (savedBest < bestTime) {
            bestTime = savedBest;
        }

        // Determine the winner and update scores
        determineWinner();

        // Update the best time if a new record was set
        updateBestTime();

        // Display all the results on screen
        displayResults();

        // Set up button click handlers
        setupButtons();
    }

    /**
     * Determine who won this round and update scores.
     * Returns: 1 = Player 1 wins, 2 = Player 2 wins, 0 = tie/draw
     */
    private int determineWinner() {
        int winner = 0;

        // Case 1: Player 1 had a false start - Player 2 wins
        if (player1Time == -1 && player2Time != -1) {
            winner = 2;
        }
        // Case 2: Player 2 had a false start - Player 1 wins
        else if (player2Time == -1 && player1Time != -1) {
            winner = 1;
        }
        // Case 3: Both had false starts - no winner
        else if (player1Time == -1 && player2Time == -1) {
            winner = 0;
        }
        // Case 4: Player 1 didn't respond - Player 2 wins
        else if (player1Time == -2 && player2Time > 0) {
            winner = 2;
        }
        // Case 5: Player 2 didn't respond - Player 1 wins
        else if (player2Time == -2 && player1Time > 0) {
            winner = 1;
        }
        // Case 6: Both have valid times - faster player wins
        else if (player1Time > 0 && player2Time > 0) {
            if (player1Time < player2Time) {
                winner = 1;
            } else if (player2Time < player1Time) {
                winner = 2;
            }
            // If equal, it's a tie (winner stays 0)
        }

        // Update scores based on the winner
        if (winner == 1) {
            player1Score++;
        } else if (winner == 2) {
            player2Score++;
        }

        return winner;
    }

    /**
     * Check if either player set a new best time record.
     */
    private void updateBestTime() {
        boolean updated = false;

        // Check Player 1's time
        if (player1Time > 0 && player1Time < bestTime) {
            bestTime = player1Time;
            updated = true;
        }
        // Check Player 2's time
        if (player2Time > 0 && player2Time < bestTime) {
            bestTime = player2Time;
            updated = true;
        }

        // Save to SharedPreferences if we have a new record
        if (updated) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit().putLong(KEY_BEST_TIME, bestTime).apply();
        }
    }

    /**
     * Display all results on the screen.
     */
    private void displayResults() {
        // ===== Round number =====
        TextView roundText = findViewById(R.id.resultRoundText);
        roundText.setText("Round " + roundNumber + " Results");

        // ===== Player 1 Results =====
        TextView p1TimeText = findViewById(R.id.resultP1Time);
        TextView p1StatusText = findViewById(R.id.resultP1Status);
        LinearLayout p1Card = findViewById(R.id.resultP1Card);

        if (player1Time == -1) {
            p1TimeText.setText("FALSE START");
            p1TimeText.setTextColor(ContextCompat.getColor(this, R.color.false_start_red));
            p1StatusText.setText("Tapped too early!");
        } else if (player1Time == -2) {
            p1TimeText.setText("NO RESPONSE");
            p1TimeText.setTextColor(ContextCompat.getColor(this, R.color.neutral_dark));
            p1StatusText.setText("Didn't tap in time");
        } else {
            p1TimeText.setText(player1Time + " ms");
            p1TimeText.setTextColor(ContextCompat.getColor(this, R.color.white));
            p1StatusText.setText("Reaction time");
        }

        // ===== Player 2 Results =====
        TextView p2TimeText = findViewById(R.id.resultP2Time);
        TextView p2StatusText = findViewById(R.id.resultP2Status);
        LinearLayout p2Card = findViewById(R.id.resultP2Card);

        if (player2Time == -1) {
            p2TimeText.setText("FALSE START");
            p2TimeText.setTextColor(ContextCompat.getColor(this, R.color.false_start_red));
            p2StatusText.setText("Tapped too early!");
        } else if (player2Time == -2) {
            p2TimeText.setText("NO RESPONSE");
            p2TimeText.setTextColor(ContextCompat.getColor(this, R.color.neutral_dark));
            p2StatusText.setText("Didn't tap in time");
        } else {
            p2TimeText.setText(player2Time + " ms");
            p2TimeText.setTextColor(ContextCompat.getColor(this, R.color.white));
            p2StatusText.setText("Reaction time");
        }

        // ===== Winner Announcement =====
        TextView winnerText = findViewById(R.id.resultWinnerText);

        // Re-determine winner for display (scores already updated)
        if (player1Time == -1 && player2Time == -1) {
            winnerText.setText("Both had false starts!\nNo winner this round");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.false_start_red));
        } else if (player1Time == -1) {
            winnerText.setText("🏆 Player 2 Wins!");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.winner_gold));
            highlightWinnerCard(p2Card);
        } else if (player2Time == -1) {
            winnerText.setText("🏆 Player 1 Wins!");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.winner_gold));
            highlightWinnerCard(p1Card);
        } else if (player1Time == -2 && player2Time == -2) {
            winnerText.setText("Neither player responded!");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.neutral_dark));
        } else if (player1Time == -2) {
            winnerText.setText("🏆 Player 2 Wins!");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.winner_gold));
            highlightWinnerCard(p2Card);
        } else if (player2Time == -2) {
            winnerText.setText("🏆 Player 1 Wins!");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.winner_gold));
            highlightWinnerCard(p1Card);
        } else if (player1Time < player2Time) {
            winnerText.setText("🏆 Player 1 Wins!");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.winner_gold));
            highlightWinnerCard(p1Card);
        } else if (player2Time < player1Time) {
            winnerText.setText("🏆 Player 2 Wins!");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.winner_gold));
            highlightWinnerCard(p2Card);
        } else {
            winnerText.setText("It's a TIE!");
            winnerText.setTextColor(ContextCompat.getColor(this, R.color.white));
        }

        // ===== Score Display =====
        TextView scoreText = findViewById(R.id.resultScoreText);
        scoreText.setText("Score  —  P1: " + player1Score + "  |  P2: " + player2Score);

        // ===== Best Time Display =====
        TextView bestTimeText = findViewById(R.id.resultBestTime);
        if (bestTime < Long.MAX_VALUE) {
            bestTimeText.setText("⚡ Best Time Ever: " + bestTime + " ms");
            bestTimeText.setVisibility(View.VISIBLE);
        } else {
            bestTimeText.setVisibility(View.GONE);
        }
    }

    /**
     * Highlight the winner's card with a gold border effect.
     *
     * @param card The LinearLayout card to highlight
     */
    private void highlightWinnerCard(LinearLayout card) {
        card.setBackgroundColor(ContextCompat.getColor(this, R.color.winner_card_bg));
    }

    /**
     * Set up click listeners for the Play Again and Main Menu buttons.
     */
    private void setupButtons() {
        Button playAgainBtn = findViewById(R.id.resultPlayAgainBtn);
        Button mainMenuBtn = findViewById(R.id.resultMainMenuBtn);

        // Play Again → Start a new round (keeping scores)
        playAgainBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("player1Score", player1Score);
            intent.putExtra("player2Score", player2Score);
            intent.putExtra("roundNumber", roundNumber + 1); // Next round
            intent.putExtra("bestTime", bestTime);
            startActivity(intent);
            finish();
        });

        // Main Menu → Return to the start screen
        mainMenuBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            // Clear the back stack so Main Menu is the only activity
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
