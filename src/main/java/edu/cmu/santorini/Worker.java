package edu.cmu.santorini;

public class Worker {
    private final Player owner;
    private final String id;

    public Worker(Player owner, String id) {
        this.owner = owner;
        this.id = id;
    }

    public Player getOwner() {
        return owner;
    }

    public String getId() {
        return id;
    }

    public boolean canMoveTo(Cell currentCell, Cell targetCell) {
        if (!currentCell.isAdjacentTo(targetCell)) {
            return false;
        }
        if (targetCell.isOccupied()) {
            return false;
        }
        if (targetCell.hasDome()) {
            return false;
        }
        return targetCell.getHeight() - currentCell.getHeight() <= 1;
    }

    public void moveTo(Cell currentCell, Cell targetCell) {
        if (!canMoveTo(currentCell, targetCell)) {
            throw new IllegalArgumentException("Invalid move.");
        }
        currentCell.removeWorker();
        targetCell.placeWorker(this);
    }

    public boolean canBuildOn(Cell currentCell, Cell targetCell) {
        if (!currentCell.isAdjacentTo(targetCell)) {
            return false;
        }
        if (targetCell.isOccupied()) {
            return false;
        }
        return !targetCell.hasDome();
    }

    public void buildOn(Cell targetCell) {
        if (targetCell.getHeight() < 3) {
            targetCell.addBlock();
        } else if (targetCell.getHeight() == 3) {
            targetCell.addDome();
        } else {
            throw new IllegalArgumentException("Invalid build target.");
        }
    }
}