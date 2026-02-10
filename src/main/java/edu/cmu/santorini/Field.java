package edu.cmu.santorini;

public class Field {
   private int level;
   private boolean hasDome;
   private Worker occupied;
   
   public Field() {
       this.level = 0;
       this.hasDome = false;
       this.occupied = null;
   }
public int getLevel() {
        return level;
    }

    public boolean hasDome() {
        return hasDome;
    }

    public boolean hasWorker() {
        return occupied != null;
    }

    public Worker getOccupant() {
        return occupied;
    }

    public boolean isOccupied() {
        return hasDome || occupied != null;
    }

    public void placeWorker(Worker worker) {
        if (isOccupied()) {
            throw new IllegalStateException("Cannot place worker on occupied field.");
        }
        occupied = worker;
    }

    public void removeWorker() {
        if (occupied == null) {
            throw new IllegalStateException("No worker to remove.");
        }
        occupied = null;
    }

    public void buildBlock() {
        if (isOccupied()) {
            throw new IllegalStateException("Cannot build on occupied field.");
        }
        if (hasDome) {
            throw new IllegalStateException("Cannot build on a dome.");
        }
        if (level >= 3) {
            throw new IllegalStateException("Cannot build block above level 3.");
        }
        level += 1;
    }

    public void buildDome() {
        if (isOccupied()) {
            throw new IllegalStateException("Cannot build on occupied field.");
        }
        if (level != 3) {
            throw new IllegalStateException("Can only build a dome on level 3.");
        }
        hasDome = true;
    }
}
