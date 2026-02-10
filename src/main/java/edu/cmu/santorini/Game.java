package edu.cmu.santorini;

import java.util.HashMap;
import java.util.Map;

public class Game {
    private final Grid grid;

    private final Worker a1 = new Worker(Player.PLAYER1, "A1");
    private final Worker a2 = new Worker(Player.PLAYER1, "A2");
    private final Worker b1 = new Worker(Player.PLAYER2, "B1");
    private final Worker b2 = new Worker(Player.PLAYER2, "B2");

    private final Map<String, Worker> workersById;
    private final Map<Worker, Position> positions;

    private Player currentPlayer;
    private Worker selectedWorker;
    private Player winner;

    private Phase phase;

    private enum Phase {
        SETUP, MUST_SELECT, MUST_MOVE, MUST_BUILD, FINISHED
    }

    public Game() {
        this.grid = new Grid();
        this.workersById = new HashMap<>();
        this.positions = new HashMap<>();

        workersById.put(a1.getId(), a1);
        workersById.put(a2.getId(), a2);
        workersById.put(b1.getId(), b1);
        workersById.put(b2.getId(), b2);

        this.currentPlayer = Player.PLAYER1;    
        this.selectedWorker = null;
        this.winner = null;
        this.phase = Phase.SETUP;
    }

    public Grid getGrid() {
        return grid;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Player getWinner() {
        return winner;
    }

    public boolean isFinished() {
        return phase == Phase.FINISHED;
    }

   
    public void placeWorker(String workerId, Position pos) {
        ensureNotFinished();

        if (phase != Phase.SETUP) {
            throw new IllegalStateException("Cannot place workers after setup.");
        }

        Worker w = requireWorker(workerId);

        if (positions.containsKey(w)) {
            throw new IllegalArgumentException("Worker already placed: " + workerId);
        }

        if (!grid.inBounds(pos)) {
            throw new IllegalArgumentException("Out of bounds: " + pos);
        }

        if (grid.isOccupied(pos)) {
            throw new IllegalArgumentException("Field occupied: " + pos);
        }

        grid.placeWorker(w, pos);
        positions.put(w, pos);

       
        if (positions.size() == 4) {
            phase = Phase.MUST_SELECT;
        }
    }

    
    public void selectWorker(String workerId) {
        ensureNotFinished();

        if (phase != Phase.MUST_SELECT) {
            throw new IllegalStateException("Not the right time to select a worker.");
        }

        Worker w = requireWorker(workerId);

        if (w.getOwner() != currentPlayer) {
            throw new IllegalArgumentException("Cannot select opponent's worker.");
        }

        if (!positions.containsKey(w)) {
            throw new IllegalArgumentException("Worker not placed: " + workerId);
        }

        selectedWorker = w;
        phase = Phase.MUST_MOVE;
    }

   
    public void moveSelectedWorker(Position to) {
        ensureNotFinished();

        if (phase != Phase.MUST_MOVE) {
            throw new IllegalStateException("Not the right time to move.");
        }
        if (selectedWorker == null) {
            throw new IllegalStateException("No worker selected.");
        }
        if (!grid.inBounds(to)) {
            throw new IllegalArgumentException("Out of bounds: " + to);
        }

        Position from = positions.get(selectedWorker);
        if (from == null) {
            throw new IllegalStateException("Selected worker has no position.");
        }

        if (!from.isAdjacent(to)) {
            throw new IllegalArgumentException("Destination not adjacent.");
        }
        if (grid.isOccupied(to)) {
            throw new IllegalArgumentException("Destination occupied.");
        }

        int fromLevel = grid.levelAt(from);
        int toLevel = grid.levelAt(to);
        if (toLevel - fromLevel > 1) {
            throw new IllegalArgumentException("Cannot climb more than 1 level.");
        }

       
        grid.moveWorker(from, to);
        positions.put(selectedWorker, to);

       
        if (toLevel == 3) {
            winner = currentPlayer;
            phase = Phase.FINISHED;
            return;
        }

        phase = Phase.MUST_BUILD;
    }

   
    public void build(Position where, BuildType type) {
        ensureNotFinished();

        if (phase != Phase.MUST_BUILD) {
            throw new IllegalStateException("Not the right time to build.");
        }
        if (selectedWorker == null) {
            throw new IllegalStateException("No worker selected.");
        }
        if (!grid.inBounds(where)) {
            throw new IllegalArgumentException("Out of bounds: " + where);
        }

        Position workerPos = positions.get(selectedWorker);

        if (!workerPos.isAdjacent(where)) {
            throw new IllegalArgumentException("Build location not adjacent.");
        }
        if (grid.isOccupied(where)) {
            throw new IllegalArgumentException("Build location occupied.");
        }

        int level = grid.levelAt(where);

        if (type == BuildType.DOME) {
            if (level != 3) {
                throw new IllegalArgumentException("Can only build dome on level 3.");
            }
            grid.buildDome(where);
        } else {
           
            if (level >= 3) {
                throw new IllegalArgumentException("Cannot build block above level 3.");
            }
            grid.buildBlock(where);
        }

       
        selectedWorker = null;
        currentPlayer = (currentPlayer == Player.PLAYER1) ? Player.PLAYER2 : Player.PLAYER1;
        phase = Phase.MUST_SELECT;
    }

    private void ensureNotFinished() {
        if (phase == Phase.FINISHED) {
            throw new IllegalStateException("Game is finished.");
        }
    }

    private Worker requireWorker(String workerId) {
        Worker w = workersById.get(workerId);
        if (w == null) {
            throw new IllegalArgumentException("Unknown worker id: " + workerId);
        }
        return w;
    }
}
