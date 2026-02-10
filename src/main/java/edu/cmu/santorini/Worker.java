package edu.cmu.santorini;

public class Worker {
    private final Player ownder;
    private final String id;

    public Worker(Player owner, String id) {
        this.ownder = owner;
        this.id = id;
    }
    public Player getOwner() {
        return this.ownder;
    }
    public String getId() {
        return this.id;
    }
}
