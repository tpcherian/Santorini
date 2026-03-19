package edu.cmu.santorini;

public class Tower {
    private int height;
    private boolean hasDome;

    public Tower() {
        this.height = 0;
        this.hasDome = false;
    }

    public int getHeight() {
        return height;
    }

    public boolean hasDome() {
        return hasDome;
    }

    public void increaseHeight() {
        if (hasDome) {
            throw new IllegalStateException("Cannot increase height after a dome is placed.");
        }
        if (height >= 3) {
            throw new IllegalStateException("Cannot increase height above 3.");
        }
        height++;
    }

    public void addDome() {
        if (hasDome) {
            throw new IllegalStateException("Dome already exists.");
        }
        if (height != 3) {
            throw new IllegalStateException("A dome can only be placed on height 3.");
        }
        hasDome = true;
    }
}