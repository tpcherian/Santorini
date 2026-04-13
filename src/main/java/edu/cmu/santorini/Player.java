package edu.cmu.santorini;

import java.util.List;

public class Player {
    private final String id;
    private final Worker worker1;
    private final Worker worker2;

    public Player(String id, String firstWorkerId, String secondWorkerId) {
        this.id = id;
        this.worker1 = new Worker(this, firstWorkerId);
        this.worker2 = new Worker(this, secondWorkerId);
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
}