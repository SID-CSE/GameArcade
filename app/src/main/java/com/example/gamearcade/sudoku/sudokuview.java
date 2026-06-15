package com.example.gamearcade.sudoku;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gamearcade.ChatDialogFragment;
import com.example.gamearcade.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class sudokuview extends AppCompatActivity {

    private SudokuBoard sudokuBoard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sudokuview);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        FloatingActionButton chatFab = findViewById(R.id.chatFab);
        chatFab.setOnClickListener(v -> {
            // Launch the reusable chat component
            ChatDialogFragment chatFragment = new ChatDialogFragment();
            chatFragment.show(getSupportFragmentManager(), "ChatDialog");
        });

        sudokuBoard = findViewById(R.id.sudokuBoard);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnCheck = findViewById(R.id.btnCheck);

        btnBack.setOnClickListener(v -> finish());

        btnCheck.setOnClickListener(v -> {
            if (!sudokuBoard.isBoardComplete()) {
                showAlert("Incomplete", "Please complete the Sudoku before checking!");
            } else {
                if (sudokuBoard.isSudokuCorrect()) {
                    showAlert("Correct!", "So far good!");
                } else {
                    showAlert("Wrong Answer", "The solution is incorrect. Try again!");
                }
            }
        });


        int[] btnIds = {
                R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6,
                R.id.btn7, R.id.btn8, R.id.btn9
        };

        for (int i = 0; i < btnIds.length; i++) {
            final int number = i + 1;
            Button btn = findViewById(btnIds[i]);
            btn.setOnClickListener(v -> sudokuBoard.setSelectedNumber(number));
        }
    }

    private void showAlert(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
