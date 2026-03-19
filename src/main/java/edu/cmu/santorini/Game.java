package edu.cmu.santorini;

import java.util.HashMap;
import java.util.Map;

public class Game {
    private enum Phase {
        SETUP,
        MUST_SELECT,
        MUST_MOVE,
        MUST_BUILD,
        FINISHED
    }

    private final Board board;
    private final Player player1;
    private final Player player2;
    private final Map<String, Worker> workersById;

    private Player currentPlayer;
    private Player winner;
    private Worker selectedWorker;
    private Phase phase;
    private int placedWorkers;

    public Game() {
        this.board = new Board();
        this.player1 = new Player("PLAYER1", "A1", "A2");
        this.player2 = new Player("PLAYER2", "B1", "B2");
        this.workersById = new HashMap<>();

        registerWorkers(player1);
        registerWorkers(player2);

        start();
    }

    private void registerWorkers(Player player) {
        for (Worker worker : player.getWorkers()) {
            workersById.put(worker.getId(), worker);
        }
    }

    public void start() {
        this.currentPlayer = player1;
        this.winner = null;
        this.selectedWorker = null;
        this.phase = Phase.SETUP;
        this.placedWorkers = 0;
    }

    public Board getBoard() {
        return board;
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

    public Worker getWorkerById(String workerId) {
        Worker worker = workersById.get(workerId);
        if (worker == null) {
            throw new IllegalArgumentException("Unknown worker id: " + workerId);
        }
        return worker;
    }

    public void placeWorker(Worker worker, Cell targetCell) {
        ensurePhase(Phase.SETUP);

        if (board.findCellOfWorker(worker) != null) {
            throw new IllegalArgumentException("Worker has already been placed.");
        }
        if (targetCell.isOccupied() || targetCell.hasDome()) {
            throw new IllegalArgumentException("Cannot place worker on target cell.");
        }

        targetCell.placeWorker(worker);
        placedWorkers++;

        if (placedWorkers == 4) {
            phase = Phase.MUST_SELECT;
            currentPlayer = player1;
        }
    }

    public void placeWorker(String workerId, int row, int col) {
        placeWorker(getWorkerById(workerId), board.getCell(row, col));
    }

    public void selectWorker(Worker worker) {
        ensurePhase(Phase.MUST_SELECT);

        if (!currentPlayer.ownsWorker(worker)) {
            throw new IllegalArgumentException("Selected worker does not belong to current player.");
        }
        if (board.findCellOfWorker(worker) == null) {
            throw new IllegalArgumentException("Worker has not been placed.");
        }

        selectedWorker = worker;
        phase = Phase.MUST_MOVE;
    }

    public void selectWorker(String workerId) {
        selectWorker(getWorkerById(workerId));
    }

    public void move(Worker worker, Cell targetCell) {
        ensurePhase(Phase.MUST_MOVE);

        if (worker != selectedWorker) {
            throw new IllegalArgumentException("Worker must be the selected worker.");
        }
        if (!currentPlayer.ownsWorker(worker)) {
            throw new IllegalArgumentException("Worker does not belong to current player.");
        }

        Cell sourceCell = board.findCellOfWorker(worker);
        if (sourceCell == null) {
            throw new IllegalStateException("Worker is not on the board.");
        }
        if (!worker.canMoveTo(sourceCell, targetCell)) {
            throw new IllegalArgumentException("Invalid move.");
        }

        worker.moveTo(sourceCell, targetCell);

        if (targetCell.getHeight() == 3) {
            winner = currentPlayer;
            phase = Phase.FINISHED;
            return;
        }

        phase = Phase.MUST_BUILD;
    }

    public void move(int row, int col) {
        move(selectedWorker, board.getCell(row, col));
    }

    public void build(Worker worker, Cell targetCell) {
        ensurePhase(Phase.MUST_BUILD);

        if (worker != selectedWorker) {
            throw new IllegalArgumentException("Worker must be the selected worker.");
        }
        if (!currentPlayer.ownsWorker(worker)) {
            throw new IllegalArgumentException("Worker does not belong to current player.");
        }

        Cell workerCell = board.findCellOfWorker(worker);
        if (workerCell == null) {
            throw new IllegalStateException("Worker is not on the board.");
        }
        if (!worker.canBuildOn(workerCell, targetCell)) {
            throw new IllegalArgumentException("Invalid build.");
        }

        worker.buildOn(targetCell);
        nextTurn();
    }

    public void build(int row, int col) {
        build(selectedWorker, board.getCell(row, col));
    }

    public void nextTurn() {
        selectedWorker = null;
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
        phase = Phase.MUST_SELECT;
    }

    private void ensurePhase(Phase expectedPhase) {
        if (phase == Phase.FINISHED) {
            throw new IllegalStateException("Game is already finished.");
        }
        if (phase != expectedPhase) {
            throw new IllegalStateException("Operation is not allowed in the current phase.");
        }
    }
}