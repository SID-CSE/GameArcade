package com.example.gamearcade;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.LayoutInflater;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gamearcade.mastermind.MastermindActivity;
import com.example.gamearcade.nqueens.NQueensActivity;
import com.example.gamearcade.ratinmaze.RatinmazeActivity;
import com.example.gamearcade.sudoku.sudoku;
import com.example.gamearcade.taxitycoon.GameActivity;
import com.example.gamearcade.toh.TowerOfHanoiActivity;

public class MainActivity extends AppCompatActivity {

    private View nQueensCard, towerOfHanoiCard, RatinmazeCard;
    private View SudokuCard, TaxiTycoonCard, MastermindCard;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        nQueensCard       = findViewById(R.id.card_nqueens);
        towerOfHanoiCard  = findViewById(R.id.card_toh);
        RatinmazeCard     = findViewById(R.id.card_rim);
        SudokuCard        = findViewById(R.id.card_sudoku);
        TaxiTycoonCard    = findViewById(R.id.card_taxitycoon);
        MastermindCard    = findViewById(R.id.card_mastermind);

        nQueensCard.setOnClickListener(v -> showNQueensInstructions());
        towerOfHanoiCard.setOnClickListener(v -> showTowerOfHanoiInstructions());
        RatinmazeCard.setOnClickListener(v -> showRatInMazeInstructions());
        SudokuCard.setOnClickListener(v -> showSudokuInstructions());
        TaxiTycoonCard.setOnClickListener(v -> showTaxiTycoonInstructions());
        MastermindCard.setOnClickListener(v -> showMastermindInstructions());
    }

    // -------------------------------------------------------------------------
    // 🔽 Helper: inflate scrollable dialog layout
    // -------------------------------------------------------------------------
    private View getScrollableDialog(String textContent) {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_scrollable, null);
        TextView textView = dialogView.findViewById(R.id.dialogText);
        textView.setText(textContent);
        return dialogView;
    }

    // -------------------------------------------------------------------------
    // 🎯 N-Queens
    // -------------------------------------------------------------------------
    private void showNQueensInstructions() {
        String info =
                "The N-Queens puzzle is a famous logic and chess-based problem.\n\n" +
                        "🎯 Objective:\n" +
                        "Place N queens on an N×N chessboard so that no two queens attack each other.\n\n" +
                        "⚔ Queens attack in three ways:\n" +
                        "• Same row\n" +
                        "• Same column\n" +
                        "• Same diagonal\n\n" +
                        "🧠 How to Play:\n" +
                        "• Tap cells to place queens.\n" +
                        "• Think carefully before placing.\n" +
                        "• If conflicts occur, reposition your queens.\n\n" +
                        "✨ Strategy Tips:\n" +
                        "• Start placing queens from the first column.\n" +
                        "• Use backtracking logic.\n" +
                        "• Try to avoid symmetrical configurations.\n\n" +
                        "Solve the challenge with pure logic!";

        new AlertDialog.Builder(this)
                .setTitle("How to Play: N-Queens")
                .setView(getScrollableDialog(info))
                .setPositiveButton("Start Game", (d, i) ->
                        startActivity(new Intent(MainActivity.this, NQueensActivity.class)))
                .setNegativeButton("Close", null)
                .show();
    }

    // -------------------------------------------------------------------------
    // 🏛 Tower of Hanoi
    // -------------------------------------------------------------------------
    private void showTowerOfHanoiInstructions() {
        String info =
                "The Tower of Hanoi is a classical mathematical puzzle.\n\n" +
                        "🎯 Objective:\n" +
                        "Move all disks from the first peg to the third peg following strict rules.\n\n" +
                        "📏 Rules:\n" +
                        "• Only one disk can be moved at a time.\n" +
                        "• You may only move the top disk of a stack.\n" +
                        "• No larger disk may be placed on a smaller disk.\n\n" +
                        "🎮 How to Play:\n" +
                        "• Tap disks to pick them.\n" +
                        "• Tap another peg to drop them.\n" +
                        "• Try to solve in the fewest moves possible.\n\n" +
                        "🧠 Tip:\n" +
                        "The optimal number of moves is: 2ⁿ - 1.\n\n" +
                        "Enjoy the challenge — it’s all about strategy!";

        new AlertDialog.Builder(this)
                .setTitle("How to Play: Tower of Hanoi")
                .setView(getScrollableDialog(info))
                .setPositiveButton("Start Game", (d, i) ->
                        startActivity(new Intent(MainActivity.this, TowerOfHanoiActivity.class)))
                .setNegativeButton("Close", null)
                .show();
    }

    // -------------------------------------------------------------------------
    // 🐀 Rat in a Maze
    // -------------------------------------------------------------------------
    private void showRatInMazeInstructions() {
        String info =
                "Rat in a Maze is a fun path-finding puzzle.\n\n" +
                        "🎯 Objective:\n" +
                        "Help the rat reach the destination by finding a valid path through the maze.\n\n" +
                        "🧱 Rules:\n" +
                        "• You may move through white/empty cells only.\n" +
                        "• Avoid black/blocked cells.\n" +
                        "• Typically allowed moves: Down → Right → Up → Left (depending on game version).\n\n" +
                        "🎮 How to Play:\n" +
                        "• Tap to move the rat step-by-step.\n" +
                        "• Use logic to avoid dead ends.\n\n" +
                        "🧠 Tip:\n" +
                        "Try to visualize the maze like a grid and plan ahead.\n\n" +
                        "Find the safest path to escape!";

        new AlertDialog.Builder(this)
                .setTitle("How to Play: Rat in a Maze")
                .setView(getScrollableDialog(info))
                .setPositiveButton("Start Game", (d, i) ->
                        startActivity(new Intent(MainActivity.this, RatinmazeActivity.class)))
                .setNegativeButton("Close", null)
                .show();
    }

    // -------------------------------------------------------------------------
    // 🔢 Sudoku
    // -------------------------------------------------------------------------
    private void showSudokuInstructions() {
        String info =
                "Sudoku is a world-famous logic-based number placement puzzle.\n\n" +
                        "🎯 Objective:\n" +
                        "Fill the entire 9×9 grid so that every row, column, and 3×3 box contains digits 1 through 9 exactly once.\n\n" +
                        "📏 Rules:\n" +
                        "• No number may repeat in any row.\n" +
                        "• No number may repeat in any column.\n" +
                        "• No number may repeat in any 3×3 subgrid.\n\n" +
                        "🎮 How to Play:\n" +
                        "• Tap a cell to select it.\n" +
                        "• Tap a number to place it.\n" +
                        "• Use logic to deduce correct placements.\n\n" +
                        "🧠 Tips:\n" +
                        "• Start with cells that have the fewest possibilities.\n" +
                        "• Look for singles, hidden singles, and easy patterns.\n" +
                        "• Avoid guessing—use deduction.\n\n" +
                        "Become a Sudoku master one puzzle at a time!";

        new AlertDialog.Builder(this)
                .setTitle("How to Play: Sudoku")
                .setView(getScrollableDialog(info))
                .setPositiveButton("Start Game", (d, i) ->
                        startActivity(new Intent(MainActivity.this, sudoku.class)))
                .setNegativeButton("Close", null)
                .show();
    }

    // -------------------------------------------------------------------------
    // 🚕 Taxi Tycoon
    // -------------------------------------------------------------------------
    private void showTaxiTycoonInstructions() {
        String info =
                "Taxi Tycoon is a strategy & management simulation game.\n\n" +
                        "🎯 Objective:\n" +
                        "Earn money by picking up passengers, managing fuel, and upgrading your taxi.\n\n" +
                        "🎮 How to Play:\n" +
                        "• Drive through the city and find passengers.\n" +
                        "• Tap to pick up customers.\n" +
                        "• Drop them at their destination.\n" +
                        "• Earn money for every successful ride.\n" +
                        "• Watch your fuel — refill at stations.\n\n" +
                        "💰 Strategy Tips:\n" +
                        "• Take shorter rides for fast income.\n" +
                        "• Upgrade speed and fuel efficiency.\n" +
                        "• Avoid unnecessary movement to save fuel.\n\n" +
                        "Become the richest taxi owner in town!";

        new AlertDialog.Builder(this)
                .setTitle("How to Play: Taxi Tycoon")
                .setView(getScrollableDialog(info))
                .setPositiveButton("Start Game", (d, i) ->
                        startActivity(new Intent(MainActivity.this, GameActivity.class)))
                .setNegativeButton("Close", null)
                .show();
    }

    // -------------------------------------------------------------------------
    // 🎨 Mastermind
    // -------------------------------------------------------------------------
    private void showMastermindInstructions() {
        String info =
                "Mastermind is a classic code-breaking logic game.\n\n" +
                        "🎯 Objective:\n" +
                        "Crack the secret 4-color code created by the computer.\n\n" +
                        "🎮 How the Game Works:\n" +
                        "• You have 6 colors to choose from.\n" +
                        "• Tap colors to fill 4 slots in the current row.\n" +
                        "• Press submit to check your guess.\n\n" +
                        "🟤 Feedback Pegs:\n" +
                        "• ⚫ Black Peg → Correct color AND correct position.\n" +
                        "• ⚪ White Peg → Correct color but WRONG position.\n\n" +
                        "🧠 Strategy Tips:\n" +
                        "• Start with a diverse first guess.\n" +
                        "• Use the feedback to eliminate possibilities.\n" +
                        "• Keep track of which colors appear in correct spots.\n\n" +
                        "Solve the pattern using pure logic and deduction!";

        new AlertDialog.Builder(this)
                .setTitle("How to Play: Mastermind")
                .setView(getScrollableDialog(info))
                .setPositiveButton("Start Game", (d, i) ->
                        startActivity(new Intent(MainActivity.this, MastermindActivity.class)))
                .setNegativeButton("Close", null)
                .show();
    }
}
