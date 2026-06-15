package com.example.gamearcade.taxitycoon;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.example.gamearcade.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Locale;
import com.example.gamearcade.ChatDialogFragment;
@SuppressWarnings("deprecation")
public class GameActivity extends AppCompatActivity {

    private GridMapView gridMap;
    private TextView tvTimer, tvFuel, tvScore, tvInfo;
    private Button btnReset, btnSolution, btnStartStop, btnSubmit;

    private int gridSize = 6;
    private int passengers = 5;
    private int obstaclePct = 12;
    private int timeLimit = -1;
    private int fuelLimit = -1;
    private boolean isCustom = false;

    @SuppressLint({"StaticFieldLeak", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        FloatingActionButton chatFab = findViewById(R.id.chatFab);
        chatFab.setOnClickListener(v -> {
            // Launch the reusable chat component
            ChatDialogFragment chatFragment = new ChatDialogFragment();
            chatFragment.show(getSupportFragmentManager(), "ChatDialog");
        });

        // read intent extras
        gridSize = getIntent().getIntExtra("GRID", 6);
        passengers = getIntent().getIntExtra("PASSENGERS", 5);
        obstaclePct = getIntent().getIntExtra("OBSTACLE_PCT", 12);
        timeLimit = getIntent().getIntExtra("TIME_LIMIT", -1);
        isCustom = getIntent().getBooleanExtra("IS_CUSTOM", false);
        fuelLimit = getIntent().getIntExtra("FUEL_LIMIT", -1);

        // compute defaults if not provided
        if (timeLimit <= 0) {
            // default / custom formula
            timeLimit = Math.max(10, 8 * gridSize);
        }
        if (fuelLimit <= 0) {
            // dynamic formula: fuel grows with grid size; clamped minimum
            fuelLimit = Math.max(40, 20 * gridSize);
        }

        gridMap = findViewById(R.id.gridMap);
        tvTimer = findViewById(R.id.tvTimer);
        tvFuel = findViewById(R.id.tvFuel);
        tvScore = findViewById(R.id.tvScore);
        tvInfo = findViewById(R.id.tvInfo);
        btnReset = findViewById(R.id.btnReset);
        btnSolution = findViewById(R.id.btnSolution);
        btnStartStop = findViewById(R.id.btnStartStop);
        btnSubmit = findViewById(R.id.btnSubmit);

        gridMap.setListener(new GridMapView.GridListener() {
            @Override
            public void onInfoUpdate(String info) {
                tvInfo.setText(info);
                // Show dialog for final messages that include "Final Score"
                if (info != null && info.contains("Final Score")) {
                    new AlertDialog.Builder(GameActivity.this)
                            .setTitle("Result")
                            .setMessage(info)
                            .setPositiveButton("OK", null)
                            .show();
                }
            }

            @Override
            public void onStatusUpdate(int fuel, int score, int timeLeft) {
                tvFuel.setText(String.format(Locale.US, "Fuel: %d", fuel));
                tvScore.setText(String.format(Locale.US, "Score: %d", score));
                tvTimer.setText(String.format(Locale.US, "Time: %ds", timeLeft));
                if (timeLeft <= 10) tvTimer.setTextColor(0xFFFF0000); else tvTimer.setTextColor(0xFF000000);
            }
        });

        // pass computed time and fuel limits into gridMap.setup
        gridMap.setup(gridSize, passengers, obstaclePct, timeLimit, fuelLimit);

        btnReset.setOnClickListener(v -> {
            gridMap.resetState();
            tvInfo.setText("Reset");
            btnStartStop.setText("Start");
        });

        btnSolution.setOnClickListener(v -> {
            // compute optimal order (for remaining passengers)
            new AsyncTask<Void, Void, ArrayList<Integer>>() {
                @Override
                protected void onPreExecute() {
                    tvInfo.setText("Computing solution...");
                }

                @Override
                protected ArrayList<Integer> doInBackground(Void... voids) {
                    return gridMap.exactBestOrder();
                }

                @Override
                protected void onPostExecute(final ArrayList<Integer> result) {
                    if (result == null || result.size() == 0) {
                        // fallback to nearest neighbor
                        ArrayList<Integer> nn = gridMap.nearestNeighborOrder();
                        if (nn == null || nn.size() == 0) {
                            showAlert("Solution", "No solution available.");
                            tvInfo.setText("No solution.");
                            return;
                        } else {
                            showSolutionDialog(nn);
                            return;
                        }
                    }
                    showSolutionDialog(result);
                }
            }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
        });

        btnStartStop.setOnClickListener(v -> {
            boolean now = gridMap.toggleTimerAndRevealGrid();
            if (now) {
                btnStartStop.setText("Stop");
                // After start, change info message to tell user how to reset/new game
                tvInfo.setText("Game started — press Reset to start a new game.");
            } else {
                btnStartStop.setText("Start");
                tvInfo.setText("Paused. Press Start to resume.");
            }
        });

        btnSubmit.setOnClickListener(v -> {
            if (!gridMap.allPassengersPicked()) {
                showAlert("Cannot submit", "You must pick up all passengers before submitting.");
                return;
            }
            if (!gridMap.isTaxiAtStart()) {
                showAlert("Cannot submit", "Taxi must return to the starting point to finish the level.");
                return;
            }
            gridMap.endGameWithReason("Submitted");
        });
    }

    private void showSolutionDialog(final ArrayList<Integer> order) {
        double est = gridMap.distanceForOrderPublic(order);
        StringBuilder sb = new StringBuilder();
        sb.append("Order (passenger indices): ");
        for (int idx : order) sb.append(idx + 1).append(" ");
        sb.append("\nEstimated distance: ").append(String.format(Locale.US, "%.0f", est));
        new AlertDialog.Builder(GameActivity.this)
                .setTitle("Solution")
                .setMessage(sb.toString())
                .setPositiveButton("Apply Route", (d, w) -> {
                    ArrayList<Integer> ids = gridMap.convertIndicesToPassengerIds(order);
                    gridMap.moveAlongPassengerIds(ids);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showAlert(String title, String msg) {
        new AlertDialog.Builder(this)
                .setTitle(title).setMessage(msg).setPositiveButton("OK", null).show();
    }
}