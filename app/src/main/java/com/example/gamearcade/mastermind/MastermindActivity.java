package com.example.gamearcade.mastermind;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gamearcade.ChatDialogFragment;
import com.example.gamearcade.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MastermindActivity extends AppCompatActivity {

    private MastermindEngine engine;
    private MastermindView gameView;

    private List<int[]> attempts;
    private List<int[]> results;

    private int[] currentGuess;
    private int selectedColor = -1;

    private TextView attemptsTv;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mastermind);

        FloatingActionButton chatFab = findViewById(R.id.chatFab);
        chatFab.setOnClickListener(v -> {
            // Launch the reusable chat component
            ChatDialogFragment chatFragment = new ChatDialogFragment();
            chatFragment.show(getSupportFragmentManager(), "ChatDialog");
        });

        engine = new MastermindEngine();
        attempts = new ArrayList<>();
        results = new ArrayList<>();

        currentGuess = new int[MastermindEngine.CODE_LEN];
        fillEmpty(currentGuess);

        gameView = findViewById(R.id.mastermindView);
        attemptsTv = findViewById(R.id.attempts_tv);

        int[] btnIds = {
                R.id.col_btn_0, R.id.col_btn_1, R.id.col_btn_2,
                R.id.col_btn_3, R.id.col_btn_4, R.id.col_btn_5
        };

        for (int i = 0; i < btnIds.length; i++) {
            final int idx = i;
            View colorBtn = findViewById(btnIds[i]);
            colorBtn.setOnClickListener(v -> {
                selectedColor = idx;
                Toast.makeText(this, "Selected Color: " + idx, Toast.LENGTH_SHORT).show();
                gameView.setData(attempts, results, currentGuess, selectedColor);
            });
        }

        Button submit = findViewById(R.id.btn_submit);
        Button reset = findViewById(R.id.btn_reset);

        submit.setOnClickListener(v -> onSubmit());
        reset.setOnClickListener(v -> resetGame());

        gameView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                handleTouch(event.getX(), event.getY(), v.getWidth(), v.getHeight());
            }
            return true;
        });

        updateView();
    }

    private void fillEmpty(int[] arr) {
        for (int i = 0; i < arr.length; i++) {
            arr[i] = -1;
        }
    }

    private void handleTouch(float x, float y, int vw, int vh) {
        if (selectedColor == -1) {
            Toast.makeText(this, "Select a color first!", Toast.LENGTH_SHORT).show();
            return;
        }


        int CODE_LEN = MastermindEngine.CODE_LEN;
        if (CODE_LEN <= 0) return;

        int MAX_ATTEMPTS = MastermindEngine.MAX_ATTEMPTS;
        float rowHeight = vh / (float) MAX_ATTEMPTS;
        float maxPegRadius = rowHeight * 0.35f;
        float maxPegDiameter = vw / (float)(CODE_LEN + 1);
        float pegRadius = Math.min(maxPegRadius, maxPegDiameter / 2.0f);

        float pegSpacing = 0;
        if (CODE_LEN > 1) {
            pegSpacing = (vw - 2 * pegRadius) / (float)(CODE_LEN - 1);
        }
        float left = pegRadius;
        float topOffset = pegRadius + 8f;

        int tappedRow = (int) ((y - topOffset + (rowHeight / 2)) / rowHeight);


        int closestCol = -1;
        float minDistance = Float.MAX_VALUE;

        for (int i = 0; i < CODE_LEN; i++) {
            float pegCenterX = left + i * pegSpacing;
            float distance = Math.abs(x - pegCenterX);

            if (distance < minDistance) {
                minDistance = distance;
                closestCol = i;
            }
        }

        int currentRowIndex = attempts.size();

        if (closestCol != -1 && tappedRow == currentRowIndex && tappedRow < MAX_ATTEMPTS) {
            currentGuess[closestCol] = selectedColor;
            updateView();
        }
    }

    private void onSubmit() {
        for (int val : currentGuess) {
            if (val == -1) {
                Toast.makeText(this, "Complete your guess first!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        attempts.add(currentGuess.clone());
        int[] eval = engine.evaluateGuess(currentGuess);
        results.add(eval);

        gameView.setData(attempts, results, currentGuess, selectedColor);

        if (engine.isWin(currentGuess)) {
            Toast.makeText(this, "🎉 You cracked the code!", Toast.LENGTH_LONG).show();
            Toast.makeText(this, "Secret: " + arrayToString(engine.getSecret()), Toast.LENGTH_LONG).show();
            return;
        }

        if (attempts.size() >= MastermindEngine.MAX_ATTEMPTS) {
            Toast.makeText(this, "❌ Out of attempts!\nSecret: " +
                    arrayToString(engine.getSecret()), Toast.LENGTH_LONG).show();
            gameView.setData(attempts, results, currentGuess, selectedColor);
            return;
        }

        currentGuess = new int[MastermindEngine.CODE_LEN];
        fillEmpty(currentGuess);
        updateView();
    }

    private void updateView() {
        attemptsTv.setText("Attempts: " + attempts.size() + "/" + MastermindEngine.MAX_ATTEMPTS);
        gameView.setData(attempts, results, currentGuess, selectedColor);
    }

    private void resetGame() {
        engine.newGame();
        attempts.clear();
        results.clear();
        currentGuess = new int[MastermindEngine.CODE_LEN];
        fillEmpty(currentGuess);
        selectedColor = -1;

        Toast.makeText(this, "Game Reset!", Toast.LENGTH_SHORT).show();
        updateView();
    }

    private String arrayToString(int[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i : arr) sb.append(i).append(" ");
        return sb.toString().trim();
    }
}