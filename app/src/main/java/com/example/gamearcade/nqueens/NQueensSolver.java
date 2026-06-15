package com.example.gamearcade.nqueens;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NQueensSolver {

    /**
     * Solves the N-Queens problem and returns all unique solutions.
     * Each solution is a List<Integer> where the index represents the row
     * and the value represents the column where a queen is placed.
     *
     * @param n The size of the chessboard (N x N).
     * @return A list of all unique N-Queens solutions.
     */
    public static List<List<Integer>> solveNQueens(int n) {
        List<List<Integer>> allSolutions = new ArrayList<>();
        int[] board = new int[n]; // board[i] stores the column of the queen in row i
        Arrays.fill(board, -1); // Initialize board with no queens

        solve(n, 0, board, allSolutions);
        return allSolutions;
    }

    private static void solve(int n, int row, int[] board, List<List<Integer>> allSolutions) {
        if (row == n) {
            // All queens placed successfully, add to solutions
            List<Integer> solution = new ArrayList<>();
            for (int col : board) {
                solution.add(col);
            }
            allSolutions.add(solution);
            return;
        }

        for (int col = 0; col < n; col++) {
            if (isSafe(n, row, col, board)) {
                board[row] = col; // Place queen
                solve(n, row + 1, board, allSolutions); // Recur for next row
                board[row] = -1; // Backtrack: remove queen
            }
        }
    }

    private static boolean isSafe(int n, int currentRow, int currentCol, int[] board) {
        for (int prevRow = 0; prevRow < currentRow; prevRow++) {
            int prevCol = board[prevRow];

            if (prevCol == currentCol) {
                return false;
            }

            if (Math.abs(prevRow - currentRow) == Math.abs(prevCol - currentCol)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a given queen placement is a valid N-Queens solution.
     * This version expects `placement` to be a list of column indices, one for each row.
     *
     * @param n The board size.
     * @param placement A list where `placement.get(i)` is the column of the queen in row `i`.
     * @return True if the placement is a valid solution, false otherwise.
     */
    public static boolean isValidSolution(int n, List<Integer> placement) {
        if (placement == null) {
            return false;
        }

        // Use a set to check for unique columns from the user's placement
        Set<Integer> cols = new HashSet<>(placement);

        // If the number of queens is not N, or they aren't in unique columns, it's invalid.
        if (placement.size() != n || cols.size() != n) {
            return false;
        }

        // Convert List<Integer> to int[] for checking
        int[] board = new int[n];
        for (int i = 0; i < n; i++) {
            board[i] = placement.get(i);
        }

        // Validate all pairs of queens
        for (int r = 0; r < n; r++) {
            for (int prevR = 0; prevR < r; prevR++) {
                int prevC = board[prevR];
                int currentC = board[r];

                // Check if same column (already handled by set, but good for safety)
                if (prevC == currentC) {
                    return false;
                }

                // Check if same diagonal
                if (Math.abs(prevR - r) == Math.abs(prevC - currentC)) {
                    return false;
                }
            }
        }
        return true; // If no conflicts found, it's a valid solution
    }

    public static Set<String> getConflictingQueens(int n, Set<String> queenPositions) {
        Set<String> conflictingQueens = new HashSet<>();
        List<String> queenList = new ArrayList<>(queenPositions);

        for (int i = 0; i < queenList.size(); i++) {
            for (int j = i + 1; j < queenList.size(); j++) {
                String[] pos1 = queenList.get(i).split("_");
                String[] pos2 = queenList.get(j).split("_");

                if (pos1.length < 2 || pos2.length < 2) continue; // Safety check

                int r1 = Integer.parseInt(pos1[0]);
                int c1 = Integer.parseInt(pos1[1]);
                int r2 = Integer.parseInt(pos2[0]);
                int c2 = Integer.parseInt(pos2[1]);

                boolean conflict = false;
                // Check row conflict
                if (r1 == r2) conflict = true;
                // Check column conflict
                if (c1 == c2) conflict = true;
                // Check diagonal conflict
                if (Math.abs(r1 - r2) == Math.abs(c1 - c2)) conflict = true;

                if (conflict) {
                    conflictingQueens.add(queenList.get(i));
                    conflictingQueens.add(queenList.get(j));
                }
            }
        }
        return conflictingQueens;
    }
}