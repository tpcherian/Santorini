package edu.cmu.santorini;

import java.util.ArrayList;
import java.util.List;

public class Board {
    public static final int SIZE = 5;
    private final Cell[][] cells;

    public Board() {
        this.cells = new Cell[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col] = new Cell(row, col);
            }
        }
    }

    public boolean isWithinBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public boolean isWithinBounds(Position position) {
        return isWithinBounds(position.getRow(), position.getCol());
    }

    public Cell getCell(int row, int col) {
        if (!isWithinBounds(row, col)) {
            throw new IllegalArgumentException("Cell is out of bounds.");
        }
        return cells[row][col];
    }

    public Cell getCell(Position position) {
        return getCell(position.getRow(), position.getCol());
    }

    public List<Cell> getAdjacentCells(Cell cell) {
        List<Cell> adjacent = new ArrayList<>();
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                int newRow = cell.getRow() + dr;
                int newCol = cell.getCol() + dc;
                if (isWithinBounds(newRow, newCol)) {
                    adjacent.add(getCell(newRow, newCol));
                }
            }
        }
        return adjacent;
    }

    public Cell findCellOfWorker(Worker worker) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (cells[row][col].getOccupant() == worker) {
                    return cells[row][col];
                }
            }
        }
        return null;
    }
}