package com.example.gamearcade.sudoku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.Random;

public class SudokuBoard extends View {

    private final int boardSize = 9;
    private float cellSize;
    private Paint linePaint;
    private Paint textPaint;
    private int[][] puzzle = new int[9][9];
    private boolean[][] isFixed = new boolean[9][9];
    private int selectedRow = -1;
    private int selectedCol = -1;
    private int selectedNumber = 0;

    public SudokuBoard(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
        generateRandomPuzzle();
    }

    private void init() {
        linePaint = new Paint();
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setColor(Color.BLACK);
        linePaint.setStrokeWidth(2);

        textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(60);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }
    private void generateRandomPuzzle() {
        Random random = new Random();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (random.nextFloat() < 0.25) {
                    puzzle[i][j] = random.nextInt(9) + 1;
                    isFixed[i][j] = true;
                } else {
                    puzzle[i][j] = 0;
                    isFixed[i][j] = false;
                }
            }
        }
    }
    public void setSelectedNumber(int number) {
        selectedNumber = number;
        if (selectedRow != -1 && selectedCol != -1 && !isFixed[selectedRow][selectedCol]) {
            puzzle[selectedRow][selectedCol] = selectedNumber;
            invalidate();
        }
    }
    public void clearSelectedCell() {
        if (selectedRow != -1 && selectedCol != -1 && !isFixed[selectedRow][selectedCol]) {
            puzzle[selectedRow][selectedCol] = 0;
            invalidate();
        }
    }
    public boolean isBoardComplete() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (puzzle[i][j] == 0) return false;
            }
        }
        return true;
    }
    public boolean isSudokuCorrect() {

        for (int i = 0; i < 9; i++) {
            boolean[] seen = new boolean[10];
            for (int j = 0; j < 9; j++) {
                int num = puzzle[i][j];
                if (num < 1 || num > 9 || seen[num]) return false;
                seen[num] = true;
            }
        }
        for (int j = 0; j < 9; j++) {
            boolean[] seen = new boolean[10];
            for (int i = 0; i < 9; i++) {
                int num = puzzle[i][j];
                if (num < 1 || num > 9 || seen[num]) return false;
                seen[num] = true;
            }
        }
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                boolean[] seen = new boolean[10];
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        int num = puzzle[row + i][col + j];
                        if (num < 1 || num > 9 || seen[num]) return false;
                        seen[num] = true;
                    }
                }
            }
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        cellSize = getWidth() / 9f;
        for (int i = 0; i <= 9; i++) {
            linePaint.setStrokeWidth(i % 3 == 0 ? 6 : 2);
            canvas.drawLine(i * cellSize, 0, i * cellSize, getWidth(), linePaint);
            canvas.drawLine(0, i * cellSize, getWidth(), i * cellSize, linePaint);
        }
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (puzzle[r][c] != 0) {
                    float x = c * cellSize + cellSize / 2;
                    float y = r * cellSize + cellSize * 0.7f;

                    if (isFixed[r][c]) {
                        textPaint.setColor(Color.BLACK);
                    } else {
                        textPaint.setColor(Color.BLUE);
                    }

                    canvas.drawText(String.valueOf(puzzle[r][c]), x, y, textPaint);
                }
            }
        }
        if (selectedRow != -1 && selectedCol != -1) {
            Paint highlightPaint = new Paint();
            highlightPaint.setColor(Color.parseColor("#FFD700"));
            highlightPaint.setStyle(Paint.Style.FILL);
            highlightPaint.setAlpha(100);
            canvas.drawRect(selectedCol * cellSize, selectedRow * cellSize,
                    (selectedCol + 1) * cellSize, (selectedRow + 1) * cellSize, highlightPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            selectedCol = (int) (event.getX() / cellSize);
            selectedRow = (int) (event.getY() / cellSize);
            if (selectedNumber != 0 && !isFixed[selectedRow][selectedCol]) {
                puzzle[selectedRow][selectedCol] = selectedNumber;
            }

            invalidate();
            return true;
        }
        return false;
    }
}