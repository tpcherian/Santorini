package edu.cmu.santorini;

public class Cell {
    private final int row;
    private final int col;
    private Worker occupant;
    private Tower tower;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.occupant = null;
        this.tower = null;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Worker getOccupant() {
        return occupant;
    }

    public Tower getTower() {
        return tower;
    }

    public boolean isOccupied() {
        return occupant != null;
    }

    public boolean hasDome() {
        return tower != null && tower.hasDome();
    }

    public int getHeight() {
        return tower == null ? 0 : tower.getHeight();
    }

    public void placeWorker(Worker worker) {
        if (isOccupied()) {
            throw new IllegalStateException("Cell is already occupied.");
        }
        if (hasDome()) {
            throw new IllegalStateException("Cannot place a worker on a dome.");
        }
        this.occupant = worker;
    }

    public void removeWorker() {
        if (occupant == null) {
            throw new IllegalStateException("No worker is on this cell.");
        }
        this.occupant = null;
    }

    public void addBlock() {
        if (isOccupied()) {
            throw new IllegalStateException("Cannot build on an occupied cell.");
        }
        if (hasDome()) {
            throw new IllegalStateException("Cannot build on a dome.");
        }
        if (tower == null) {
            tower = new Tower();
        }
        tower.increaseHeight();
    }

    public void addDome() {
        if (isOccupied()) {
            throw new IllegalStateException("Cannot build on an occupied cell.");
        }
        if (tower == null) {
            throw new IllegalStateException("Cannot build a dome on ground level.");
        }
        tower.addDome();
    }

    public boolean isAdjacentTo(Cell other) {
        int rowDiff = Math.abs(this.row - other.row);
        int colDiff = Math.abs(this.col - other.col);
        return (rowDiff <= 1 && colDiff <= 1) && !(rowDiff == 0 && colDiff == 0);
    }
}