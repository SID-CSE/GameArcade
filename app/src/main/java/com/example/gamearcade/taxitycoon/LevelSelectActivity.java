package com.example.gamearcade.taxitycoon;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gamearcade.R;

/**
 * Updated LevelSelectActivity: passes adaptive time for custom level.
 * Level configs are: {gridSize, passengers, obstaclePct}
 * Time is computed in GameActivity using gridSize or passed value.
 */
public class LevelSelectActivity extends AppCompatActivity {

    // configs: gridSize, passengers, obstaclePct
    private final int[][] levelConfigs = new int[][]{
            {4, 2, 8},   // L1 easiest
            {5, 3, 10},  // L2
            {6, 4, 12},  // L3
            {7, 5, 15},  // L4
            {8, 6, 18},  // L5
            {9, 7, 20}   // L6 hardest
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_select);

        Button b1 = findViewById(R.id.btnLevel1);
        Button b2 = findViewById(R.id.btnLevel2);
        Button b3 = findViewById(R.id.btnLevel3);
        Button b4 = findViewById(R.id.btnLevel4);
        Button b5 = findViewById(R.id.btnLevel5);
        Button b6 = findViewById(R.id.btnLevel6);
        Button bc = findViewById(R.id.btnCustom);

        b1.setOnClickListener(v -> launchLevel(1));
        b2.setOnClickListener(v -> launchLevel(2));
        b3.setOnClickListener(v -> launchLevel(3));
        b4.setOnClickListener(v -> launchLevel(4));
        b5.setOnClickListener(v -> launchLevel(5));
        b6.setOnClickListener(v -> launchLevel(6));
        bc.setOnClickListener(v -> {
            Intent i = new Intent(LevelSelectActivity.this, GameActivity.class);
            // custom: choose default grid 6x6 but set AUTO_TIME flag so game calculates time = gridSize*8
            i.putExtra("GRID", 6);
            i.putExtra("PASSENGERS", 5);
            i.putExtra("OBSTACLE_PCT", 12);
            i.putExtra("AUTO_TIME", true);
            startActivity(i);
        });
    }

    private void launchLevel(int level) {
        int[] cfg = levelConfigs[level - 1];
        Intent i = new Intent(LevelSelectActivity.this, GameActivity.class);
        i.putExtra("GRID", cfg[0]);
        i.putExtra("PASSENGERS", cfg[1]);
        i.putExtra("OBSTACLE_PCT", cfg[2]);
        // set specific time per level (harder levels less time)
        int time;
        switch (level) {
            case 1: time = 60; break;
            case 2: time = 55; break;
            case 3: time = 50; break;
            case 4: time = 45; break;
            case 5: time = 40; break;
            case 6: time = 35; break;
            default: time = 50;
        }
        i.putExtra("TIME_LIMIT", time);
        startActivity(i);
    }
}