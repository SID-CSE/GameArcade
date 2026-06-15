package com.example.gamearcade.sudoku;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast; // Added for testing

import com.example.gamearcade.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.gamearcade.ChatDialogFragment;
public class sudoku extends AppCompatActivity {

    Button btnEasy, btnMedium, btnHard, btnPlay;
    String selectedDifficulty = "Easy"; // Default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sudoku);


        // 1. Link Views
        btnEasy = findViewById(R.id.btnEasy);
        btnMedium = findViewById(R.id.btnMedium);
        btnHard = findViewById(R.id.btnHard);
        btnPlay = findViewById(R.id.btnPlay);

        // 2. Set initial color (highlight Easy by default)
        updateButtonColors(btnEasy);

        // 3. Click Listeners for Difficulty
        btnEasy.setOnClickListener(v -> {
            selectedDifficulty = "Easy";
            updateButtonColors(btnEasy);
        });

        btnMedium.setOnClickListener(v -> {
            selectedDifficulty = "Medium";
            updateButtonColors(btnMedium);
        });

        btnHard.setOnClickListener(v -> {
            selectedDifficulty = "Hard";
            updateButtonColors(btnHard);
        });

        // 4. Click Listener for Play
        btnPlay.setOnClickListener(v -> {
            // Check if the Activity actually exists before crashing
            try {
                Intent intent = new Intent(sudoku.this, sudokuview.class);
                intent.putExtra("difficulty", selectedDifficulty);
                startActivity(intent);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(sudoku.this, "Error: MainActivity2 not found!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Helper method to highlight the selected button and dim the others
    private void updateButtonColors(Button selectedBtn) {
        // Reset all to gray (or your default color)
        btnEasy.setBackgroundColor(Color.GRAY);
        btnMedium.setBackgroundColor(Color.GRAY);
        btnHard.setBackgroundColor(Color.GRAY);

        // Highlight the selected one (e.g., Blue)
        selectedBtn.setBackgroundColor(Color.WHITE);
    }
}