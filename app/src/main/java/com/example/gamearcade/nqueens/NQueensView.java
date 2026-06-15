package com.example.gamearcade.nqueens;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.gamearcade.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NQueensView extends View {

    private int boardSize = 4; // Default N
    private float cellSize;
    private float padding = 20f; // Padding around the board
    private float boardLeft, boardTop, boardRight, boardBottom;

    private Paint lightSquarePaint;
    private Paint darkSquarePaint;
    private Paint conflictPaint;
    private Bitmap queenBitmap;

    private int viewWidth = 0;
    private int viewHeight = 0;

    private Set<String> queenPositions = new HashSet<>();

    // Listener for taps on squares
    public interface OnSquareTappedListener {
        void onSquareTapped(int row, int col);
    }
    private OnSquareTappedListener onSquareTappedListener;

    // Flag to enable/disable conflict highlighting
    private boolean highlightConflicts = true;

    public void setOnSquareTappedListener(OnSquareTappedListener listener) {
        this.onSquareTappedListener = listener;
    }

    public NQueensView(Context context) {
        super(context);
        init();
    }

    public NQueensView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public NQueensView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        lightSquarePaint = new Paint();
        lightSquarePaint.setColor(Color.parseColor("#E0E0E0")); // Light gray

        darkSquarePaint = new Paint();
        darkSquarePaint.setColor(Color.parseColor("#757575")); // Dark gray

        conflictPaint = new Paint();
        conflictPaint.setColor(Color.parseColor("#FF5252")); // Red for conflicts
        conflictPaint.setAlpha(150); // Semi-transparent

        loadQueenBitmap(R.drawable.ic_queen);
    }

    private void loadQueenBitmap(int drawableResId) {
        Drawable drawable = ContextCompat.getDrawable(getContext(), drawableResId);
        if (drawable != null) {
            // Create a mutable bitmap from the drawable
            if (drawable.getIntrinsicWidth() <= 0 || drawable.getIntrinsicHeight() <= 0) {
                queenBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888); // Workaround for bad drawables
            } else {
                queenBitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
            }
            Canvas canvas = new Canvas(queenBitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
        }
    }

    // --- MODIFIED ---
    public void setBoardSize(int size) {
        this.boardSize = size;
        queenPositions.clear();
        recalculateBoardDimensions();

        invalidate(); // Redraw
    }

    public void toggleQueen(int row, int col) {
        String pos = row + "_" + col;
        if (queenPositions.contains(pos)) {
            queenPositions.remove(pos);
        } else {
            queenPositions.add(pos);
        }
        invalidate(); // Redraw with new queen placement
    }

    public void clearQueens() {
        queenPositions.clear();
        invalidate();
    }

    /**
     * Sets queens on the board based on a provided solution (list of column indices for each row).
     * @param solution A list where index i is the row and value is the column of the queen.
     */
    public void setQueensFromSolution(List<Integer> solution) {
        clearQueens();
        if (solution != null && solution.size() == boardSize) {
            for (int r = 0; r < boardSize; r++) {
                int c = solution.get(r);
                if (c >= 0 && c < boardSize) { // Ensure column is within bounds
                    queenPositions.add(r + "_" + c);
                }
            }
        }
        invalidate();
    }

    /**
     * Returns the current queen placement as a list of column indices, suitable for the solver.
     * It only includes rows that actually have a queen.
     */
    public List<Integer> getCurrentQueenPlacement() {
        int[] placement = new int[boardSize];
        Arrays.fill(placement, -1); // -1 indicates no queen in row

        for (String pos : queenPositions) {
            String[] parts = pos.split("_");
            int r = Integer.parseInt(parts[0]);
            int c = Integer.parseInt(parts[1]);
            if (r >= 0 && r < boardSize) {
                // If multiple queens in a row, this will take the last one.
                placement[r] = c;
            }
        }

        List<Integer> finalPlacement = new ArrayList<>();
        for (int col : placement) {
            if (col != -1) { // Only add rows that have a queen
                finalPlacement.add(col);
            }
        }
        return finalPlacement;
    }


    public void setHighlightConflicts(boolean highlightConflicts) {
        this.highlightConflicts = highlightConflicts;
        invalidate();
    }

    private void recalculateBoardDimensions() {
        // Wait until the view has valid dimensions and board size
        if (viewWidth <= 0 || viewHeight <= 0 || boardSize <= 0) {
            return;
        }

        // Calculate the maximum possible board size based on view dimensions
        float availableWidth = viewWidth - 2 * padding;
        float availableHeight = viewHeight - 2 * padding;
        float minDimension = Math.min(availableWidth, availableHeight);

        // This calculation now uses the *current* boardSize
        cellSize = minDimension / boardSize;

        // Calculate board position to center it
        boardLeft = (viewWidth - cellSize * boardSize) / 2;
        boardTop = (viewHeight - cellSize * boardSize) / 2;
        boardRight = boardLeft + cellSize * boardSize;
        boardBottom = boardTop + cellSize * boardSize;

        // Re-load and scale the queen bitmap to fit the new cell size
        loadQueenBitmap(R.drawable.ic_queen); // Load original first
        int queenSize = (int) (cellSize * 0.8f); // Queen takes 80% of cell

        // Add safety checks before scaling bitmap
        if (queenBitmap != null && queenSize > 0) {
            if (queenBitmap.getWidth() > 0 && queenBitmap.getHeight() > 0) {
                queenBitmap = Bitmap.createScaledBitmap(queenBitmap, queenSize, queenSize, true);
            }
        }
    }
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        // Store the new dimensions
        this.viewWidth = w;
        this.viewHeight = h;

        // Do the initial calculation
        recalculateBoardDimensions();
    }
    // --- END MODIFIED ---

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (boardSize <= 0 || cellSize <= 0) return;

        // Draw chessboard squares
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                float left = boardLeft + col * cellSize;
                float top = boardTop + row * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;

                Paint squarePaint = ((row + col) % 2 == 0) ? lightSquarePaint : darkSquarePaint;
                canvas.drawRect(left, top, right, bottom, squarePaint);
            }
        }

        if (highlightConflicts) {
            Set<String> conflictingQueens = NQueensSolver.getConflictingQueens(boardSize, queenPositions);
            for (String pos : conflictingQueens) {
                String[] parts = pos.split("_");
                int r = Integer.parseInt(parts[0]);
                int c = Integer.parseInt(parts[1]);

                float left = boardLeft + c * cellSize;
                float top = boardTop + r * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;
                canvas.drawRect(left, top, right, bottom, conflictPaint);
            }
        }

        // Draw queens
        if (queenBitmap != null) {
            for (String pos : queenPositions) {
                String[] parts = pos.split("_");
                int r = Integer.parseInt(parts[0]);
                int c = Integer.parseInt(parts[1]);

                if (r >= 0 && r < boardSize && c >= 0 && c < boardSize) {
                    float queenLeft = boardLeft + c * cellSize + (cellSize - queenBitmap.getWidth()) / 2;
                    float queenTop = boardTop + r * cellSize + (cellSize - queenBitmap.getHeight()) / 2;
                    canvas.drawBitmap(queenBitmap, queenLeft, queenTop, null);
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            float y = event.getY();

            // Check if touch is within the board boundaries
            if (x >= boardLeft && x < boardRight && y >= boardTop && y < boardBottom) {
                int col = (int) ((x - boardLeft) / cellSize);
                int row = (int) ((y - boardTop) / cellSize);

                if (row >= 0 && row < boardSize && col >= 0 && col < boardSize) {
                    if (onSquareTappedListener != null) {
                        onSquareTappedListener.onSquareTapped(row, col);
                    }
                }
            }
            return true;
        }
        return super.onTouchEvent(event);
    }
}