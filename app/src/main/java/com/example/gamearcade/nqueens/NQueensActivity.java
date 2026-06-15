package com.example.gamearcade.nqueens;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.gamearcade.ChatDialogFragment;
import com.example.gamearcade.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class NQueensActivity extends AppCompatActivity {

    private NQueensView nQueensView;
    private Spinner boardSizeSpinner;
    private Button checkSolutionButton;
    private Button solveButton;
    private Button nextSolutionButton;
    private Button prevSolutionButton;
    private TextView solutionStatusTextView;
    private TextView solutionCountTextView;

    private int boardSize = 4; // Default board size
    private List<List<Integer>> currentSolutions; // List of all solutions found by solver
    private int currentSolutionIndex = -1; // Index for navigating solutions

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nqueens);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        FloatingActionButton chatFab = findViewById(R.id.chatFab);
        chatFab.setOnClickListener(v -> {
            ChatDialogFragment chatFragment = new ChatDialogFragment();
            chatFragment.show(getSupportFragmentManager(), "ChatDialog");
        });

        nQueensView = findViewById(R.id.nQueensView);
        boardSizeSpinner = findViewById(R.id.boardSizeSpinner);
        checkSolutionButton = findViewById(R.id.checkSolutionButton);
        solveButton = findViewById(R.id.solveButton);
        nextSolutionButton = findViewById(R.id.nextSolutionButton);
        prevSolutionButton = findViewById(R.id.prevSolutionButton);
        solutionStatusTextView = findViewById(R.id.solutionStatusTextView);
        solutionCountTextView = findViewById(R.id.solutionCountTextView);

        setupSpinner();
        setupButtons();
        setupNQueensView();

        startGame(boardSize);
    }

    private void setupSpinner() {
        List<Integer> sizes = new ArrayList<>();
        for (int i = 4; i <= 10; i++) {
            sizes.add(i);
        }
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sizes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        boardSizeSpinner.setAdapter(adapter);
        boardSizeSpinner.setSelection(sizes.indexOf(boardSize));

        boardSizeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedSize = (int) parent.getItemAtPosition(position);
                if (selectedSize != boardSize) {
                    boardSize = selectedSize;
                    startGame(boardSize);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupButtons() {
        checkSolutionButton.setOnClickListener(v -> checkCurrentSolution());
        solveButton.setOnClickListener(v -> solveNQueens());
        nextSolutionButton.setOnClickListener(v -> navigateSolution(1));
        prevSolutionButton.setOnClickListener(v -> navigateSolution(-1));
    }

    private void setupNQueensView() {
        nQueensView.setOnSquareTappedListener((row, col) -> {
            nQueensView.toggleQueen(row, col);
            solutionStatusTextView.setText("");
            solutionCountTextView.setText("");
            currentSolutions = null;
            currentSolutionIndex = -1;
            updateSolutionNavigationButtons();
        });
    }

    private void startGame(int size) {
        nQueensView.setBoardSize(size);
        nQueensView.clearQueens();
        solutionStatusTextView.setText("");
        solutionCountTextView.setText("");
        currentSolutions = null;
        currentSolutionIndex = -1;
        updateSolutionNavigationButtons();
    }

    @SuppressLint("StringFormatInvalid")
    private void checkCurrentSolution() {
        List<Integer> currentPlacement = nQueensView.getCurrentQueenPlacement();
        if (currentPlacement.size() != boardSize) {
            solutionStatusTextView.setText(getString(R.string.not_enough_queens, boardSize));
            solutionStatusTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            nQueensView.setHighlightConflicts(true);
            Toast.makeText(this, "Place " + boardSize + " queens first.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isValid = NQueensSolver.isValidSolution(boardSize, currentPlacement);

        if (isValid) {
            solutionStatusTextView.setText(R.string.valid_solution);
            solutionStatusTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            Toast.makeText(this, "Congratulations! Valid solution.", Toast.LENGTH_LONG).show();
            nQueensView.setHighlightConflicts(false);
        } else {
            solutionStatusTextView.setText(R.string.invalid_solution);
            solutionStatusTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            Toast.makeText(this, "Invalid solution. Conflicts present.", Toast.LENGTH_SHORT).show();
            nQueensView.setHighlightConflicts(true);
        }
    }

    @SuppressLint("StringFormatInvalid")
    private void solveNQueens() {
        nQueensView.clearQueens();
        currentSolutions = NQueensSolver.solveNQueens(boardSize);
        nQueensView.setHighlightConflicts(false);

        if (currentSolutions.isEmpty()) {
            solutionStatusTextView.setText(getString(R.string.no_solutions, boardSize));
            solutionCountTextView.setText("");
            currentSolutionIndex = -1;
        } else {
            currentSolutionIndex = 0;
            displayCurrentSolution();
            solutionStatusTextView.setText(R.string.auto_solved);
            solutionStatusTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        }
        updateSolutionNavigationButtons();
    }

    private void displayCurrentSolution() {
        if (currentSolutions != null && !currentSolutions.isEmpty() && currentSolutionIndex != -1) {
            List<Integer> solution = currentSolutions.get(currentSolutionIndex);
            nQueensView.setQueensFromSolution(solution);
            solutionCountTextView.setText(getString(R.string.solution_count, currentSolutionIndex + 1, currentSolutions.size()));
            solutionStatusTextView.setText("");
        }
    }

    private void navigateSolution(int direction) {
        if (currentSolutions == null || currentSolutions.isEmpty()) {
            Toast.makeText(this, "No solutions to navigate.", Toast.LENGTH_SHORT).show();
            return;
        }

        currentSolutionIndex += direction;

        if (currentSolutionIndex < 0) {
            currentSolutionIndex = currentSolutions.size() - 1;
        } else if (currentSolutionIndex >= currentSolutions.size()) {
            currentSolutionIndex = 0;
        }
        displayCurrentSolution();
        updateSolutionNavigationButtons();
    }

    private void updateSolutionNavigationButtons() {
        boolean enable = currentSolutions != null && currentSolutions.size() > 1;
        nextSolutionButton.setEnabled(enable);
        prevSolutionButton.setEnabled(enable);
    }
}
