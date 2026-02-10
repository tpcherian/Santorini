package edu.cmu.santorini;

public class Grid {
    public static final int SIZE = 5;
    private final Field[][] fields;
    public Grid() {
        fields = new Field[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                fields[r][c] = new Field();
            }
        }
    }
    public boolean inBounds(Position pos) {
        return pos.getRow() >= 0 && pos.getRow() < SIZE && pos.getCol() >= 0 && pos.getCol() < SIZE;
    }

    public Field fieldAt(Position p) {
        if (!inBounds(p)) {
            throw new IllegalArgumentException("Position out of bounds: " + p);
        }
        return fields[p.getRow()][p.getCol()];
    }

    public boolean isOccupied(Position p) {
        return fieldAt(p).isOccupied();
    }

    public int levelAt(Position p) {
        return fieldAt(p).getLevel();
    }

    public boolean hasDome(Position p) {
        return fieldAt(p).hasDome();
    }

    public Worker workerAt(Position p) {
        return fieldAt(p).getOccupant();
    }

    public void placeWorker(Worker w, Position p) {
        fieldAt(p).placeWorker(w);
    }

    public void moveWorker(Position from, Position to) {
        Field src = fieldAt(from);
        Field dst = fieldAt(to);

        Worker w = src.getOccupant();
        if (w == null) {
            throw new IllegalStateException("No worker at source.");
        }

        dst.placeWorker(w);
        src.removeWorker();
    }

    public void buildBlock(Position p) {
        fieldAt(p).buildBlock();
    }

    public void buildDome(Position p) {
        fieldAt(p).buildDome();
    }
}

