package com.example.gamearcade.mastermind;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.List;

public class MastermindView extends View {

    private List<int[]> attempts;
    private List<int[]> results;
    private int[] currentGuess;
    private int selectedColor = -1;

    private Paint pegPaint;
    private Paint emptyPaint;
    private Paint strokePaint;
    private Paint textPaint;

    private int[] colorMap;

    public MastermindView(Context context) {
        super(context);
        init();
    }

    public MastermindView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        pegPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        emptyPaint.setStyle(Paint.Style.STROKE);
        emptyPaint.setStrokeWidth(3);

        strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(4);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(36f);

        colorMap = new int[]{
                0xFFE53935, // red
                0xFFFB8C00, // orange
                0xFFFDD835, // yellow
                0xFF43A047, // green
                0xFF1E88E5, // blue
                0xFF8E24AA  // purple
        };
    }

    public void setData(List<int[]> attempts, List<int[]> results, int[] currentGuess, int selectedColor) {
        this.attempts = attempts;
        this.results = results;
        this.currentGuess = currentGuess;
        this.selectedColor = selectedColor;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        int CODE_LEN = MastermindEngine.CODE_LEN;
        int MAX_ATTEMPTS = MastermindEngine.MAX_ATTEMPTS;

        int rows = MAX_ATTEMPTS;
        float rowHeight = height / (float) rows;

        float resTotalWidth = (4 * 0.3f + 0.5f * 0.3f + 0.3f) * rowHeight * 0.35f;
        float rightPadding = resTotalWidth + 10f;

        float maxPegRadius = rowHeight * 0.35f;
        float codeAreaWidth = width - rightPadding;
        float maxPegDiameter = codeAreaWidth / (float)CODE_LEN;
        float pegRadius = Math.min(maxPegRadius, maxPegDiameter / 2.0f);

        float left = pegRadius;

        float pegSpacing = 0;
        if (CODE_LEN > 1) {
            pegSpacing = (codeAreaWidth - 2 * pegRadius) / (float)(CODE_LEN - 1);
        } else if (CODE_LEN == 1) {
            pegSpacing = 0;
            left = codeAreaWidth / 2.0f;
        } else {
            return;
        }

        float topOffset = pegRadius + 8f;

        float resRadius = pegRadius * 0.3f;
        float resGap = resRadius * 0.5f;

        float lastPegCenterX = left + (CODE_LEN > 0 ? (CODE_LEN - 1) * pegSpacing : 0);
        float resultStartX = lastPegCenterX + pegRadius + resGap;

        float resCx1 = resultStartX + resRadius;                 // Left column X center
        float resCx2 = resCx1 + resRadius * 2 + resGap;          // Right column X center

        float resCy1Offset = -resRadius - resGap / 2;       // Top Row Offset
        float resCy2Offset = resRadius + resGap / 2;        // Bottom Row Offset


        for (int r = 0; r < rows; r++) {
            float cy = topOffset + r * rowHeight;

            int[] guess = null;
            if (attempts != null && r < attempts.size()) {
                guess = attempts.get(r);
            } else if (attempts != null && r == attempts.size() && currentGuess != null) {
                guess = currentGuess;
            }

            if (guess != null) {
                for (int i = 0; i < CODE_LEN; i++) {
                    float cx = left + i * pegSpacing;

                    if (guess[i] >= 0) {
                        pegPaint.setColor(colorMap[guess[i]]);
                        canvas.drawCircle(cx, cy, pegRadius, pegPaint);
                    } else {
                        emptyPaint.setColor(0xFFCCCCCC);
                        canvas.drawCircle(cx, cy, pegRadius, emptyPaint);
                    }
                }

                if (results != null && r < results.size()) {
                    int black = results.get(r)[0];
                    int white = results.get(r)[1];

                    pegPaint.setColor(0xFF000000); // Black fill
                    for (int b = 0; b < black; b++) {
                        // Position based on index (0, 1 = top row; 2, 3 = bottom row)
                        float resY = (b < 2) ? (cy + resCy1Offset) : (cy + resCy2Offset);
                        float resX = (b % 2 == 0) ? resCx1 : resCx2;

                        canvas.drawCircle(resX, resY, resRadius, pegPaint);
                    }

                    pegPaint.setColor(0xFFFFFFFF); // White fill
                    emptyPaint.setColor(0xFF000000); // Black stroke for contrast
                    for (int w = 0; w < white; w++) {
                        int index = black + w; // Start indexing white pegs from where black pegs left off

                        float resY = (index < 2) ? (cy + resCy1Offset) : (cy + resCy2Offset);
                        float resX = (index % 2 == 0) ? resCx1 : resCx2;

                        canvas.drawCircle(resX, resY, resRadius, pegPaint);     // Draw white fill
                        canvas.drawCircle(resX, resY, resRadius, emptyPaint);  // Draw black stroke
                    }
                }
            }
            // Future empty rows
            else {
                for (int i = 0; i < CODE_LEN; i++) {
                    float cx = left + i * pegSpacing;
                    emptyPaint.setColor(0xFFCCCCCC);
                    canvas.drawCircle(cx, cy, pegRadius, emptyPaint);
                }
            }

            canvas.drawLine(0, cy + pegRadius + 6, width, cy + pegRadius + 6, strokePaint);
        }
    }
}