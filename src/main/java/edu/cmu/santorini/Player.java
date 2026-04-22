package edu.cmu.santorini;

import java.util.List;

public class Player {
    private final String id;
    private final Worker worker1;
    private final Worker worker2;
    private GodCard godCard; // optional — null means no god card

    public Player(String id, String firstWorkerId, String secondWorkerId) {
        this.id = id;
        this.worker1 = new Worker(this, firstWorkerId);
        this.worker2 = new Worker(this, secondWorkerId);
        this.godCard = null;
    }

    public String getId() {
        return id;
    }

    public List<Worker> getWorkers() {
        return java.util.Arrays.asList(worker1, worker2);
    }

    public boolean ownsWorker(Worker worker) {
        return worker == worker1 || worker == worker2;
    }

    /** Returns this player's GodCard, or null if they have none. */
    public GodCard getGodCard() {
        return godCard;
    }

    /** Assigns a GodCard to this player. Pass null to remove any card. */
    public void setGodCard(GodCard godCard) {
        this.godCard = godCard;
    }

    /**
     * Returns a GodCard that is safe to call hooks on.
     * If the player has no card, returns a default no-op GodCard.
     */
    public GodCard effectiveGodCard() {
        return godCard != null ? godCard : new GodCard() {};
    }
}