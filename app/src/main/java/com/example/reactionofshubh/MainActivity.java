package com.example.reactionofshubh;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity - The start screen / main menu of the Reaction Test game.
 *
 * Displays:
 *   - Game title and description
 *   - Instructions on how to play
 *   - "Start Round" button to begin the game
 *   - Best reaction time record (loaded from SharedPreferences)
 *
 * This is the launcher activity - the first screen users see when
 * they open the app.
 */
public class MainActivity extends AppCompatActivity {

    // SharedPreferences for persisting the best time across app launches
    private static final String PREFS_NAME = "ReactionGamePrefs";
    private static final String KEY_BEST_TIME = "bestTime";

    private TextView bestTimeText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Find UI elements
        Button startButton = findViewById(R.id.startButton);
        Button resetBestBtn = findViewById(R.id.resetBestBtn);
        bestTimeText = findViewById(R.id.bestTimeText);

        // Display the best time record
        displayBestTime();

        // Start Round button → launches the GameActivity
        startButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GameActivity.class);

            // Pass the best time so the game can track it across rounds
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            long bestTime = prefs.getLong(KEY_BEST_TIME, Long.MAX_VALUE);
            intent.putExtra("bestTime", bestTime);

            // Start fresh scores for a new session
            intent.putExtra("player1Score", 0);
            intent.putExtra("player2Score", 0);
            intent.putExtra("roundNumber", 1);

            startActivity(intent);
        });

        // Reset best time button
        resetBestBtn.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit().remove(KEY_BEST_TIME).apply();
            displayBestTime();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh best time when returning from a game
        displayBestTime();
    }

    /**
     * Load and display the best reaction time from SharedPreferences.
     */
    private void displayBestTime() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        long bestTime = prefs.getLong(KEY_BEST_TIME, Long.MAX_VALUE);

        if (bestTime < Long.MAX_VALUE) {
            bestTimeText.setText("⚡ Best Time: " + bestTime + " ms");
            bestTimeText.setVisibility(View.VISIBLE);
        } else {
            bestTimeText.setText("No records yet — play a round!");
            bestTimeText.setVisibility(View.VISIBLE);
        }
    }
}