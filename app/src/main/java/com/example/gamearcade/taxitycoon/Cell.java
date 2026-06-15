package com.example.gamearcade.taxitycoon;

public class Cell {
    public int row, col;
    public boolean isObstacle = false;
    public boolean hasPassenger = false;
    public int passengerId = -1;
    public Cell(int r, int c, boolean obstacle) {
        this.row = r; this.col = c; this.isObstacle = obstacle;
    }
}