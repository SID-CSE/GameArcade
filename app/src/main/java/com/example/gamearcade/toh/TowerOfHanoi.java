package com.example.gamearcade.toh;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TowerOfHanoi extends View {

    // Paints for drawing
    private Paint pegPaint;
    private Paint diskPaint;
    private Paint selectedDiskPaint;

    // List of colors for the disks
    private List<Integer> diskColors;

    // Game state data
    private List<Integer>[] towers;
    private int selectedTower = -1;
    private int numDisks = 3;

    // Dimensions
    private float pegWidth = 0f;
    private final float diskHeight = 60f;
    private final float baseHeight = 40f;
    private final float pegTopPadding = 100f;

    // Listener for tap events
    public interface OnTowerTappedListener {
        void onTowerTapped(int tappedTowerIndex);
    }
    private OnTowerTappedListener onTowerTappedListener;

    public void setOnTowerTappedListener(OnTowerTappedListener listener) {
        this.onTowerTappedListener = listener;
    }

    // Constructors
    public TowerOfHanoi(Context context) {
        super(context);
        init();
    }

    public TowerOfHanoi(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public TowerOfHanoi(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    /**
     * Initializes all the Paint objects and default data.
     */
    private void init() {
        pegPaint = new Paint();
        pegPaint.setColor(Color.DKGRAY);
        pegPaint.setStrokeWidth(15f);

        diskPaint = new Paint();
        diskPaint.setStyle(Paint.Style.FILL);

        selectedDiskPaint = new Paint();
        selectedDiskPaint.setStyle(Paint.Style.STROKE);
        selectedDiskPaint.setColor(Color.YELLOW);
        selectedDiskPaint.setStrokeWidth(8f);

        diskColors = Arrays.asList(
                Color.parseColor("#E53935"), // Red
                Color.parseColor("#FB8C00"), // Orange
                Color.parseColor("#FFD600"), // Yellow
                Color.parseColor("#43A047"), // Green
                Color.parseColor("#1E88E5"), // Blue
                Color.parseColor("#3949AB"), // Indigo
                Color.parseColor("#8E24AA")  // Violet
        );

        // Initialize with empty array, setGameData will populate it.
        towers = new ArrayList[0];
    }

    /**
     * Updates the view with new game state data and triggers a redraw.
     */
    public void setGameData(List<Integer>[] towers, int selectedTower, int numDisks) {
        this.towers = towers;
        this.selectedTower = selectedTower;
        this.numDisks = numDisks;
        invalidate(); // Request a redraw
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = (float) getWidth();
        float h = (float) getHeight();

        // Width of each tower's area
        pegWidth = w / 3;
        float pegBaseY = h - baseHeight;

        // 1. Draw the base
        canvas.drawRect(0f, pegBaseY, w, h, pegPaint);

        // 2. Draw the three pegs
        for (int i = 0; i <= 2; i++) {
            float pegX = pegWidth * (i + 0.5f);
            canvas.drawLine(pegX, pegTopPadding, pegX, pegBaseY, pegPaint);
        }

        if (towers.length == 0) return;

        // 3. Draw the disks
        for (int i = 0; i <= 2; i++) {
            float pegX = pegWidth * (i + 0.5f);
            List<Integer> tower = towers[i];

            // Draw disks from bottom to top
            for (int j = 0; j < tower.size(); j++) {
                int diskSize = tower.get(j); // This is the integer value (1 to numDisks)

                // Calculate disk width. The largest disk (numDisks) should be almost pegWidth.
                float maxDiskWidth = pegWidth * 0.9f;
                float diskWidth = (maxDiskWidth / numDisks) * diskSize;

                float diskTop = pegBaseY - (j + 1) * diskHeight;
                float diskLeft = pegX - diskWidth / 2;
                float diskRight = pegX + diskWidth / 2;
                float diskBottom = diskTop + diskHeight;

                RectF rect = new RectF(diskLeft, diskTop, diskRight, diskBottom);

                // Set color based on disk size
                diskPaint.setColor(diskColors.get((diskSize - 1) % diskColors.size()));

                // Use a corner radius for a softer look
                float cornerRadius = 15f;
                canvas.drawRoundRect(rect, cornerRadius, cornerRadius, diskPaint);

                // Highlight the selected disk (top disk of the selected tower)
                if (i == selectedTower && j == tower.size() - 1) {
                    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, selectedDiskPaint);
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            // Determine which tower was tapped based on the x-coordinate
            int tappedTowerIndex = (int) (x / (getWidth() / 3));

            // Notify the listener (MainActivity)
            if (onTowerTappedListener != null) {
                onTowerTappedListener.onTowerTapped(tappedTowerIndex);
            }
            return true;
        }
        return super.onTouchEvent(event);
    }
}