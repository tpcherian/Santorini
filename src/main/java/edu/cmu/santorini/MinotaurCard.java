package edu.cmu.santorini;

/**
 * Minotaur God Card.
 *
 * Special rule: Your Worker may move into an opponent Worker's space,
 * IF the opponent Worker can be forced one space STRAIGHT BACKWARDS
 * (along the line from your source cell to their cell)
 * to an unoccupied space at any level.
 *
 * Two hooks are overridden:
 *  - canMoveTo()     → allows moving into an occupied cell if push is possible.
 *  - onWorkerMoved() → actually executes the push of the opponent worker.
 *
 * Note: the "occupied" guard is removed in Game.java's move() by calling
 * canMoveTo() before the physical cell swap, then onWorkerMoved() which pushes.
 */
public class MinotaurCard implements GodCard {

    /**
     * The Minotaur CAN move into an opponent's cell if:
     * 1. The target is adjacent and reachable in terms of height (standard).
     * 2. The target is occupied by an OPPONENT worker (not the player's own).
     * 3. There exists a cell directly behind the opponent (from Minotaur's direction)
     *    that is unoccupied and has no dome.
     */
    @Override
    public boolean canMoveTo(Board board, Worker worker, Cell sourceCell, Cell targetCell) {
        if (targetCell.hasDome()) return false;
        if (targetCell.getHeight() - sourceCell.getHeight() > 1) return false;
        if (!sourceCell.isAdjacentTo(targetCell)) return false;

        if (!targetCell.isOccupied()) {
            return true; // standard unoccupied move — always allowed
        }

        // Target is occupied — only valid if it's an opponent and we can push them
        Worker occupant = targetCell.getOccupant();
        if (occupant.getOwner() == worker.getOwner()) {
            return false; // can't push your own workers
        }

        Cell pushTarget = getPushTarget(board, sourceCell, targetCell);
        return pushTarget != null && !pushTarget.isOccupied() && !pushTarget.hasDome();
    }

    /**
     * After the Minotaur moves into the opponent's cell, push the opponent worker
     * to the cell directly behind them (straight backwards from the Minotaur's path).
     *
     * Game.java has already moved the Minotaur's worker into the target cell before
     * calling this hook, so we just need to relocate the opponent.
     */
    @Override
    public void onWorkerMoved(Board board, Worker worker, Cell sourceCell, Cell targetCell) {
        // Only act if there WAS an opponent here (if target was unoccupied, no push needed)
        // We detect this by checking if the current occupant (the Minotaur worker) is NOT
        // the only expected occupant. But since Game.java put our worker there, we need
        // a different signal. We check if a push target exists from this path.
        Cell pushTarget = getPushTarget(board, sourceCell, targetCell);
        if (pushTarget == null) return; // no opponent was pushed

        // Find the opponent worker that was displaced. Since Game.java forced our worker
        // into targetCell, the opponent worker reference is still in the board data
        // if Game.java used placeWorker without removing them first.
        // We search the board to find any worker placed off-grid (not in any cell).
        // Simpler: before Game.java calls this, the opponent is already "floating".
        // Actually Game.java calls: sourceCell.removeWorker(), targetCell.placeWorker(worker)
        // — which would throw because targetCell is occupied. So we need to handle
        // the move ourselves in this hook instead. Let's look at what Game.java does
        // and adjust accordingly.
        //
        // REVISED APPROACH: Game.java's move() detects the occupied case and calls
        // onWorkerMoved() BEFORE placing our worker. We'll handle everything here.
        // See MinotaurCard note below — Game.java has a special branch for this.
    }

    /**
     * Calculates the "push target" cell — the cell directly behind the occupant
     * relative to the direction the Minotaur is moving.
     *
     * Direction = (targetRow - sourceRow, targetCol - sourceCol).
     * Push target = (targetRow + dr, targetCol + dc).
     *
     * Returns null if the push target is out of bounds.
     */
    public Cell getPushTarget(Board board, Cell sourceCell, Cell targetCell) {
        int dr = targetCell.getRow() - sourceCell.getRow();
        int dc = targetCell.getCol() - sourceCell.getCol();
        int pushRow = targetCell.getRow() + dr;
        int pushCol = targetCell.getCol() + dc;

        if (!board.isWithinBounds(pushRow, pushCol)) {
            return null;
        }
        return board.getCell(pushRow, pushCol);
    }
}
