package com.example.gamearcade.ratinmaze;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color; // ADDED
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.gamearcade.R;

import java.util.ArrayList;
import java.util.List;

public class MazeView extends View {

    // Paint objects for drawing different parts of the maze
    private Paint wallPaint;
    private Paint pathPaint;
    private Paint ratPaint;
    private Paint exitPaint;
    private Paint visitedPaint; // New paint for visited paths
    private Paint solutionPaint;
    private List<int[][]> mazeTemplates;
    // The current maze being played (a deep copy of a template)
    private int[][] maze;
    private int currentMazeIndex = 0;

    private final int SOLUTION_PATH = 4;
    private final int SOLVER_VISITED = 5;

    private int numRows;
    private int numCols;

    // Current position of the rat
    private int ratX, ratY;
    // Position of the exit
    private int exitX, exitY;
    // Start position (to reset solver)
    private int startXPos, startYPos;

    // Cell dimensions and margins
    private float cellSize;
    private float hMargin, vMargin;

    // For tracking swipe gestures
    private float swipeStartX, swipeStartY; // Renamed to avoid confusion

    // Constructors required for a custom View
    public MazeView(Context context) {
        super(context);
        init(context);
    }

    public MazeView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public MazeView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    // Initialize paint objects and find start/exit
    private void init(Context context) {
        wallPaint = new Paint();
        wallPaint.setColor(ContextCompat.getColor(context, R.color.maze_wall));

        pathPaint = new Paint();
        pathPaint.setColor(ContextCompat.getColor(context, R.color.maze_path));

        ratPaint = new Paint();
        ratPaint.setColor(ContextCompat.getColor(context, R.color.rat_color));

        exitPaint = new Paint();
        exitPaint.setColor(ContextCompat.getColor(context, R.color.exit_color));

        visitedPaint = new Paint(); // Initialize new paint
        visitedPaint.setColor(ContextCompat.getColor(context, R.color.maze_visited_path));

        // ADDED: Initialize solution paint
        solutionPaint = new Paint();
        solutionPaint.setColor(Color.parseColor("#4CAF50")); // A nice green color

        // Define our maze levels
        mazeTemplates = new ArrayList<>();

        int[][] maze1 = {
                {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                {1, 2, 0, 0, 1, 0, 0, 0, 0, 1},
                {1, 1, 1, 0, 1, 0, 1, 1, 0, 1},
                {1, 0, 0, 0, 0, 0, 0, 1, 0, 1},
                {1, 0, 1, 1, 1, 1, 0, 1, 1, 1},
                {1, 0, 0, 0, 0, 1, 0, 0, 0, 1},
                {1, 1, 1, 1, 0, 1, 1, 1, 0, 1},
                {1, 0, 0, 0, 0, 1, 0, 0, 0, 1},
                {1, 0, 1, 1, 1, 0, 0, 1, 9, 1},
                {1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };

        int[][] maze2 = {
                {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                {1, 2, 1, 0, 0, 0, 1, 9, 0, 1},
                {1, 0, 1, 0, 1, 0, 1, 1, 0, 1},
                {1, 0, 0, 0, 1, 0, 0, 0, 0, 1},
                {1, 1, 1, 1, 1, 1, 1, 1, 0, 1},
                {1, 0, 0, 0, 0, 0, 0, 0, 0, 1},
                {1, 0, 1, 1, 1, 1, 1, 1, 1, 1},
                {1, 0, 1, 0, 0, 0, 0, 0, 0, 1},
                {1, 0, 1, 0, 1, 1, 1, 1, 0, 1},
                {1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };

        int[][] maze3 = {
                {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                {1, 2, 0, 0, 0, 1, 0, 0, 0, 1},
                {1, 1, 1, 1, 0, 1, 0, 1, 0, 1},
                {1, 0, 0, 0, 0, 1, 0, 1, 9, 1},
                {1, 0, 1, 1, 1, 1, 0, 1, 1, 1},
                {1, 0, 1, 0, 0, 0, 0, 0, 0, 1},
                {1, 0, 1, 0, 1, 1, 1, 1, 0, 1},
                {1, 0, 1, 0, 1, 0, 0, 1, 0, 1},
                {1, 0, 0, 0, 1, 0, 1, 1, 0, 1},
                {1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };

        mazeTemplates.add(maze1);
        mazeTemplates.add(maze2);
        mazeTemplates.add(maze3);

        // Load the first maze
        loadMaze(currentMazeIndex);
    }

    /**
     * Loads a maze by creating a deep copy from the template.
     * This ensures our original maze templates are not modified.
     *
     * @param index The index of the maze to load from mazeTemplates.
     */
    private void loadMaze(int index) {
        int[][] template = mazeTemplates.get(index);

        // Create a deep copy of the maze template
        maze = new int[template.length][];
        for (int i = 0; i < template.length; i++) {
            maze[i] = template[i].clone();
        }

        numRows = maze.length;
        numCols = maze[0].length;

        // Find the starting position of the rat (2) and exit (9)
        findStartAndExit();
        invalidate(); // Redraw the view
    }

    private void findStartAndExit() {
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                if (maze[r][c] == 2) {
                    ratY = r;
                    ratX = c;
                    startYPos = r; // ADDED: Store start position
                    startXPos = c; // ADDED: Store start position
                } else if (maze[r][c] == 9) {
                    exitY = r;
                    exitX = c;
                }
            }
        }
    }

    // Calculate dimensions when the view size changes
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        // Calculate the optimal cell size to fit the screen
        if (w / (float) numCols < h / (float) numRows) {
            cellSize = w / (float) (numCols + 1); // +1 for margins
        } else {
            cellSize = h / (float) (numRows + 1); // +1 for margins
        }

        // Calculate horizontal and vertical margins to center the maze
        hMargin = (w - numCols * cellSize) / 2;
        vMargin = (h - numRows * cellSize) / 2;

        invalidate(); // Redraw the view with new dimensions
    }

    // Main drawing method
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Fill the background
        canvas.drawColor(ContextCompat.getColor(getContext(), R.color.maze_path));

        // Draw each cell of the maze
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                float left = hMargin + c * cellSize;
                float top = vMargin + r * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;

                switch (maze[r][c]) {
                    case 1: // Wall
                        canvas.drawRect(left, top, right, bottom, wallPaint);
                        break;
                    case 2: // Rat
                        // Draw path first, then rat on top
                        canvas.drawRect(left, top, right, bottom, pathPaint);
                        canvas.drawCircle(left + cellSize / 2, top + cellSize / 2, cellSize / 3, ratPaint);
                        break;
                    case 9: // Exit
                        canvas.drawRect(left, top, right, bottom, exitPaint);
                        break;
                    case 3: // Visited Path (User)
                        canvas.drawRect(left, top, right, bottom, visitedPaint);
                        break;
                    // --- ADDED CASES ---
                    case SOLUTION_PATH: // Solution Path
                        canvas.drawRect(left, top, right, bottom, solutionPaint);
                        break;
                    case SOLVER_VISITED: // Solver's dead ends
                        // Draw as a slightly different visited path, or same
                        canvas.drawRect(left, top, right, bottom, visitedPaint);
                        break;
                    // --- END ADDED ---
                    default: // Path
                        canvas.drawRect(left, top, right, bottom, pathPaint);
                        break;
                }
            }
        }
    }

    // Handle touch events for swipe-based movement
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // Record the start position of the touch
                swipeStartX = event.getX();
                swipeStartY = event.getY();
                return true;

            case MotionEvent.ACTION_UP:
                // Calculate the swipe direction
                float endX = event.getX();
                float endY = event.getY();

                float deltaX = endX - swipeStartX;
                float deltaY = endY - swipeStartY;

                // Determine if it was a horizontal or vertical swipe
                if (Math.abs(deltaX) > Math.abs(deltaY)) {
                    // Horizontal swipe
                    if (deltaX > 0) {
                        moveRat(1, 0); // Move right
                    } else {
                        moveRat(-1, 0); // Move left
                    }
                } else {
                    // Vertical swipe
                    if (deltaY > 0) {
                        moveRat(0, 1); // Move down
                    } else {
                        moveRat(0, -1); // Move up
                    }
                }
                return true;
        }
        return super.onTouchEvent(event);
    }

    // --- MODIFIED: Logic to move the rat ---
    private void moveRat(int dx, int dy) {
        // ADDED: Clear any existing solver path as soon as the user moves
        clearSolverPath();

        int nextX = ratX + dx;
        int nextY = ratY + dy;

        // Check if the next move is within bounds
        if (nextX < 0 || nextX >= numCols || nextY < 0 || nextY >= numRows) {
            return; // Out of bounds
        }

        int nextCell = maze[nextY][nextX];

        // Check if the next move is a wall
        if (nextCell == 1) {
            return; // Hit a wall
        }

        int oldCellType = (nextCell == 3) ? 0 : 3;
        maze[ratY][ratX] = oldCellType;

        ratX = nextX;
        ratY = nextY;
        maze[ratY][ratX] = 2; // Place rat in the new cell

        // Redraw the maze
        invalidate();

        // Check if the rat has reached the exit
        if (ratX == exitX && ratY == exitY) {
            checkWin();
        }
    }

    private void checkWin() {
        Toast.makeText(getContext(), "You Win!", Toast.LENGTH_SHORT).show();
        // Load the next game
        newGame();
    }

    /**
     * Public method to load the next game/level.
     * This is called by the button in MainActivity and when a level is won.
     */
    public void newGame() {
        // Move to the next maze, wrap around if at the end
        currentMazeIndex = (currentMazeIndex + 1) % mazeTemplates.size();
        loadMaze(currentMazeIndex);
    }

    private void clearSolverPath() {
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                if (maze[r][c] == SOLUTION_PATH || maze[r][c] == SOLVER_VISITED) {
                    maze[r][c] = 0; // Reset to a normal path
                }
            }
        }
    }

    public void solveAndShowPath() {
        // Reset the maze to a clean state (clears user's path)
        loadMaze(currentMazeIndex);

        // Start the recursive pathfinding from the rat's start position
        boolean pathFound = findPath(startYPos, startXPos);

        if (pathFound) {
            // Put the rat and exit back, as the solver might have overwritten them
            maze[startYPos][startXPos] = 2;
            maze[exitY][exitX] = 9;
        } else {
            Toast.makeText(getContext(), "No solution found!", Toast.LENGTH_SHORT).show();
        }

        // Redraw the maze to show the solution
        invalidate();
    }

    /**
     * Recursive Depth-First Search (DFS) algorithm to find the path.
     * @param r The current row.
     * @param c The current column.
     * @return True if a path to the exit is found, false otherwise.
     */
    private boolean findPath(int r, int c) {
        // 1. Check Bounds
        if (r < 0 || r >= numRows || c < 0 || c >= numCols) {
            return false;
        }

        // 2. Check if Wall or Already Visited by Solver
        if (maze[r][c] == 1 || maze[r][c] == SOLVER_VISITED) {
            return false;
        }

        // 3. Check for Exit
        if (r == exitY && c == exitX) {
            return true; // Found the exit!
        }

        // 4. Mark as Visited by Solver
        maze[r][c] = SOLVER_VISITED;

        // 5. Explore Neighbors (Down, Right, Up, Left)
        if (findPath(r + 1, c) || // Down
                findPath(r, c + 1) || // Right
                findPath(r - 1, c) || // Up
                findPath(r, c - 1))   // Left
        {
            // Path found from this square! Mark as part of the solution.
            maze[r][c] = SOLUTION_PATH;
            return true;
        }

        // 6. Dead End
        // No path found from here. Leave as 'SOLVER_VISITED' (5)
        return false;
    }
}