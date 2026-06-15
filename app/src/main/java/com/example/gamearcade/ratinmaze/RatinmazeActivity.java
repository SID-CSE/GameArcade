package com.example.gamearcade.ratinmaze;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gamearcade.ChatDialogFragment;
import com.example.gamearcade.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class RatinmazeActivity extends AppCompatActivity {

    private MazeView mazeView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        setContentView(R.layout.activity_ratinmaze);

        FloatingActionButton chatFab = findViewById(R.id.chatFab);
        chatFab.setOnClickListener(v -> {
            ChatDialogFragment chatFragment = new ChatDialogFragment();
            chatFragment.show(getSupportFragmentManager(), "ChatDialog");
        });

        mazeView = findViewById(R.id.mazeView);
        Button newGameButton = findViewById(R.id.newGameButton);
        Button solveButton = findViewById(R.id.solveButton);

        newGameButton.setOnClickListener(v -> mazeView.newGame());
        solveButton.setOnClickListener(v -> mazeView.solveAndShowPath());
    }
}
