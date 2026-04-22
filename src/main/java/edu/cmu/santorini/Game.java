package edu.cmu.santorini;

import java.util.HashMap;
import java.util.Map;

public class Game {
    /**
     * Phases of the game:
     * SETUP           - Workers are being placed on the board (4 total).
     * MUST_SELECT     - Current player must pick one of their workers.
     * MUST_MOVE       - Selected worker must be moved to an adjacent cell.
     * MUST_BUILD      - Selected worker must build on an adjacent cell.
     * OPTIONAL_ACTION - Player may take a second build (Demeter / Hephaestus)
     *                   or skip it with pass().
     * FINISHED        - A winner has been decided; game is over.
     */
    public enum Phase {
        SETUP, MUST_SELECT, MUST_MOVE, MUST_BUILD, OPTIONAL_ACTION, FINISHED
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
    private Cell firstBuildCell; // remembered so second-build rules can check it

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

    // ── Initialisation ────────────────────────────────────────────────────────

    public void start() {
        this.currentPlayer = player1;
        this.winner = null;
        this.selectedWorker = null;
        this.phase = Phase.SETUP;
        this.placedWorkers = 0;
        this.firstBuildCell = null;
    }

    // ── God-card assignment ───────────────────────────────────────────────────

    /** Assign (or remove) the God Card for player 1. */
    public void setGodCard(String playerId, GodCard card) {
        if ("PLAYER1".equals(playerId)) {
            player1.setGodCard(card);
        } else if ("PLAYER2".equals(playerId)) {
            player2.setGodCard(card);
        } else {
            throw new IllegalArgumentException("Unknown player id: " + playerId);
        }
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public Board getBoard() { return board; }
    public Player getCurrentPlayer() { return currentPlayer; }
    public Player getWinner() { return winner; }
    public Phase getPhase() { return phase; }
    public Worker getSelectedWorker() { return selectedWorker; }
    public Cell getFirstBuildCell() { return firstBuildCell; }

    public boolean isFinished() { return phase == Phase.FINISHED; }

    public Worker getWorkerById(String workerId) {
        Worker worker = workersById.get(workerId);
        if (worker == null) {
            throw new IllegalArgumentException("Unknown worker id: " + workerId);
        }
        return worker;
    }

    // ── Setup phase ───────────────────────────────────────────────────────────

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

    // ── Select ────────────────────────────────────────────────────────────────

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

    // ── Move ──────────────────────────────────────────────────────────────────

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

        // ── GodCard hook: validate the move ───────────────────────────────────
        GodCard card = currentPlayer.effectiveGodCard();
        if (!card.canMoveTo(board, worker, sourceCell, targetCell)) {
            throw new IllegalArgumentException("Invalid move.");
        }

        if (!targetCell.isOccupied()) {
            // Standard move: just relocate the worker
            worker.moveTo(sourceCell, targetCell);
            // Call the post-move hook (no-op for standard / Pan)
            card.onWorkerMoved(board, worker, sourceCell, targetCell);
        } else {
            // Occupied move (Minotaur only): push the opponent into the cell behind them.
            if (!(card instanceof MinotaurCard)) {
                throw new IllegalArgumentException("Cannot move to an occupied cell.");
            }
            MinotaurCard minotaur = (MinotaurCard) card;
            Cell pushTarget = minotaur.getPushTarget(board, sourceCell, targetCell);
            if (pushTarget == null || pushTarget.isOccupied() || pushTarget.hasDome()) {
                throw new IllegalArgumentException("Invalid Minotaur push.");
            }
            // Push the opponent worker to the cell behind them
            Worker opponent = targetCell.getOccupant();
            targetCell.removeWorker();
            pushTarget.placeWorker(opponent);
            // Now move our worker into the vacated cell
            sourceCell.removeWorker();
            targetCell.placeWorker(worker);
            // Call post-move hook (no-op for Minotaur since push is done)
            card.onWorkerMoved(board, worker, sourceCell, targetCell);
        }

        // ── Standard win: reached level 3 ─────────────────────────────────────
        if (targetCell.getHeight() == 3) {
            winner = currentPlayer;
            phase = Phase.FINISHED;
            return;
        }

        // ── GodCard hook: extra win condition (e.g. Pan) ──────────────────────
        if (card.checkExtraWinCondition(worker, sourceCell, targetCell)) {
            winner = currentPlayer;
            phase = Phase.FINISHED;
            return;
        }

        phase = Phase.MUST_BUILD;
    }

    public void move(int row, int col) {
        move(selectedWorker, board.getCell(row, col));
    }

    // ── Build (first build of the turn) ───────────────────────────────────────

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
        firstBuildCell = targetCell; // remember for optional second-build validation

        // ── GodCard hook: does this card give an optional second build? ────────
        if (currentPlayer.effectiveGodCard().allowsSecondBuild()) {
            phase = Phase.OPTIONAL_ACTION; // player can build again or call pass()
        } else {
            nextTurn();
        }
    }

    public void build(int row, int col) {
        build(selectedWorker, board.getCell(row, col));
    }

    // ── Optional second build (Demeter / Hephaestus) ──────────────────────────

    /**
     * Attempts the optional second build. Only valid during OPTIONAL_ACTION phase.
     * The current player's GodCard is asked whether this second build location is valid.
     */
    public void buildSecond(Worker worker, Cell targetCell) {
        ensurePhase(Phase.OPTIONAL_ACTION);

        if (worker != selectedWorker) {
            throw new IllegalArgumentException("Worker must be the selected worker.");
        }

        Cell workerCell = board.findCellOfWorker(worker);
        if (workerCell == null) {
            throw new IllegalStateException("Worker is not on the board.");
        }
        if (!worker.canBuildOn(workerCell, targetCell)) {
            throw new IllegalArgumentException("Invalid build target.");
        }

        // ── GodCard hook: is this second build position valid? ─────────────────
        if (!currentPlayer.effectiveGodCard().isValidSecondBuild(firstBuildCell, targetCell)) {
            throw new IllegalArgumentException("Invalid second build for this god card.");
        }

        worker.buildOn(targetCell);
        nextTurn();
    }

    public void buildSecond(int row, int col) {
        buildSecond(selectedWorker, board.getCell(row, col));
    }

    /**
     * Player chooses to skip their optional second build and end their turn.
     * Only callable during OPTIONAL_ACTION phase.
     */
    public void pass() {
        ensurePhase(Phase.OPTIONAL_ACTION);
        nextTurn();
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    public void nextTurn() {
        selectedWorker = null;
        firstBuildCell = null;
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
        phase = Phase.MUST_SELECT;
    }

    private void ensurePhase(Phase expectedPhase) {
        if (phase == Phase.FINISHED) {
            throw new IllegalStateException("Game is already finished.");
        }
        if (phase != expectedPhase) {
            throw new IllegalStateException(
                "Operation not allowed in phase " + phase + " (expected " + expectedPhase + ")."
            );
        }
    }
}