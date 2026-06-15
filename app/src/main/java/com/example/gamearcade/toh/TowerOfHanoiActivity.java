package com.example.gamearcade.toh;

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

import com.example.gamearcade.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import com.example.gamearcade.ChatDialogFragment;
public class TowerOfHanoiActivity extends AppCompatActivity {

    // The three towers, represented as stacks (using ArrayList) of disk sizes (Integer)
    // We must initialize the array itself, and then each ArrayList inside it.
    private ArrayList<Integer>[] towers = new ArrayList[3];
    private int numDisks = 3;
    private int selectedTower = -1; // -1 means no tower is selected
    private int moves = 0;

    public com.example.gamearcade.toh.TowerOfHanoi towerView;
    private TextView movesTextView;
    private Spinner diskSpinner;
    private Button resetButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_towerofhanoi);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        FloatingActionButton chatFab = findViewById(R.id.chatFab);
        chatFab.setOnClickListener(v -> {
            // Launch the reusable chat component
            ChatDialogFragment chatFragment = new ChatDialogFragment();
            chatFragment.show(getSupportFragmentManager(), "ChatDialog");
        });

        towerView = findViewById(R.id.towerOfHanoi);
        movesTextView = findViewById(R.id.movesTextView);
        diskSpinner = findViewById(R.id.diskSpinner);
        resetButton = findViewById(R.id.resetButton);

        // Initialize the towers
        for (int i = 0; i < 3; i++) {
            towers[i] = new ArrayList<>();
        }

        setupSpinner();
        setupResetButton();
        setupTowerView();

        startGame(numDisks);
    }

    private void setupSpinner() {
        // Setup spinner to select number of disks (3 to 7)
        // Note: Android spinners work well with List<Integer>, but we use List<String> for clarity if needed.
        // Here, List<Integer> is fine.
        List<Integer> diskOptions = new ArrayList<>();
        for (int i = 3; i <= 7; i++) {
            diskOptions.add(i);
        }

        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, diskOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        diskSpinner.setAdapter(adapter);
        diskSpinner.setSelection(diskOptions.indexOf(numDisks));

        diskSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedDisks = (int) parent.getItemAtPosition(position);
                if (selectedDisks != numDisks) {
                    numDisks = selectedDisks;
                    startGame(numDisks);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void setupResetButton() {
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGame(numDisks);
            }
        });
    }

    private void setupTowerView() {
        // Set the listener for when a tower is tapped in the custom view
        towerView.setOnTowerTappedListener(new com.example.gamearcade.toh.TowerOfHanoi.OnTowerTappedListener() {
            @Override
            public void onTowerTapped(int tappedTowerIndex) {
                handleTowerTap(tappedTowerIndex);
            }
        });
    }

    /**
     * Resets the game to its initial state with the given number of disks.
     */
    private void startGame(int diskCount) {
        numDisks = diskCount;
        moves = 0;
        selectedTower = -1;
        updateMovesText();

        // Clear all towers
        for (ArrayList<Integer> tower : towers) {
            tower.clear();
        }

        // Add all disks to the first tower, largest to smallest
        for (int i = numDisks; i >= 1; i--) {
            towers[0].add(i);
        }

        // Update the custom view with the new game state
        towerView.setGameData(towers, selectedTower, numDisks);
    }

    /**
     * Handles the core game logic when a tower is tapped.
     */
    private void handleTowerTap(int tappedTowerIndex) {
        if (selectedTower == -1) {
            // No tower is selected yet. Try to pick up a disk from the tapped tower.
            if (!towers[tappedTowerIndex].isEmpty()) {
                selectedTower = tappedTowerIndex;
            }
        } else {
            // A tower is already selected. Try to move its top disk to the tapped tower.
            if (isValidMove(selectedTower, tappedTowerIndex)) {
                // Valid move: move the disk
                // Java ArrayList doesn't have removeLast(), so we get and remove from the end.
                int disk = towers[selectedTower].remove(towers[selectedTower].size() - 1);
                towers[tappedTowerIndex].add(disk);
                moves++;
                updateMovesText();

                // Check for win condition
                if (checkWin()) {
                    showWinMessage();
                }
            } else {
                // Invalid move
                Toast.makeText(this, "Invalid Move", Toast.LENGTH_SHORT).show();
            }
            // In either case, deselect the tower
            selectedTower = -1;
        }

        // Update the view to reflect the (new) selection or move
        towerView.setGameData(towers, selectedTower, numDisks);
    }

    /**
     * Checks if moving a disk from one tower to another is valid.
     */
    private boolean isValidMove(int from, int to) {
        if (from == to) {
            return false; // Cannot move to the same tower
        }
        if (towers[from].isEmpty()) {
            return false; // Cannot move from an empty tower
        }
        if (towers[to].isEmpty()) {
            return true; // Can always move to an empty tower
        }

        // A disk can only be placed on top of a larger disk
        // Java ArrayList doesn't have last(), so we get from the end.
        int diskToMove = towers[from].get(towers[from].size() - 1);
        int topDiskOnDestination = towers[to].get(towers[to].size() - 1);
        return diskToMove < topDiskOnDestination;
    }

    @SuppressLint("StringFormatInvalid")
    private void updateMovesText() {
        movesTextView.setText(getString(R.string.moves_text,
                moves));
    }

    /**
     * Checks if the game is won (all disks are on tower 2 or 3).
     */
    private boolean checkWin() {
        // Game is won if tower 1 or 2 has all the disks
        return towers[1].size() == numDisks || towers[2].size() == numDisks;
    }

    private void showWinMessage() {
        int minMoves = (int) (Math.pow(2, numDisks) - 1); // 2^n - 1
        String message = "You won in " + moves + " moves!\n(Minimum possible: " + minMoves + ")";
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        // We don't reset the game, allowing the user to see the solved state
    }
}