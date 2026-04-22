package edu.cmu.santorini;

/**
 * GodCard represents an optional rule modifier that a player can hold.
 * This interface defines "hooks" that the base game calls at key moments.
 * The default implementations here preserve the standard game rules exactly,
 * so GodCards only need to override what they actually change.
 *
 * Design: Strategy Pattern — each concrete GodCard is a strategy that plugs in
 * to the base game logic. The base game never references any specific card by name.
 */
public interface GodCard {

    /**
     * Called to determine if the given worker is allowed to move to the target cell.
     * By default, the target cell must be unoccupied (standard rule).
     * Minotaur overrides this to allow moving into an opponent's occupied cell.
     *
     * @param board     the current game board (to inspect surrounding cells)
     * @param worker    the worker attempting to move
     * @param sourceCell the cell the worker is moving FROM
     * @param targetCell the cell the worker wants to move TO
     * @return true if the move is allowed
     */
    default boolean canMoveTo(Board board, Worker worker, Cell sourceCell, Cell targetCell) {
        // Standard rule: target must be unoccupied, no dome, height at most +1
        if (targetCell.isOccupied()) return false;
        if (targetCell.hasDome()) return false;
        return targetCell.getHeight() - sourceCell.getHeight() <= 1;
    }

    /**
     * Called AFTER a worker has moved to a new cell (post-move hook).
     * By default, nothing extra happens.
     * Minotaur overrides this to push the opponent worker back.
     *
     * @param board      the current game board
     * @param worker     the worker that just moved
     * @param sourceCell the cell the worker moved FROM
     * @param targetCell the cell the worker moved TO
     */
    default void onWorkerMoved(Board board, Worker worker, Cell sourceCell, Cell targetCell) {
        // No extra behavior by default
    }

    /**
     * Called after a worker moves, to check for a special win condition beyond
     * the standard "reach level 3" rule.
     * By default, no extra win condition exists.
     * Pan overrides this to win when dropping 2 or more levels.
     *
     * @param worker     the worker that just moved
     * @param sourceCell the cell the worker moved FROM
     * @param targetCell the cell the worker moved TO
     * @return true if this GodCard's win condition is triggered
     */
    default boolean checkExtraWinCondition(Worker worker, Cell sourceCell, Cell targetCell) {
        return false;
    }

    /**
     * Called after a worker completes their FIRST build, to ask whether they
     * get an optional second build this turn. By default, no second build.
     * Demeter and Hephaestus override this to return true.
     *
     * @return true if a second build is allowed this turn
     */
    default boolean allowsSecondBuild() {
        return false;
    }

    /**
     * Called to check if a proposed second build (for gods like Demeter/Hephaestus)
     * is actually valid given the first build location.
     * By default, always valid (no constraint).
     * Demeter overrides this to disallow the same cell as the first build.
     * Hephaestus overrides this to REQUIRE the same cell (and disallow domes).
     *
     * @param firstBuildCell  the cell where the first build happened
     * @param secondBuildCell the cell where the player wants to build again
     * @return true if the second build on secondBuildCell is valid
     */
    default boolean isValidSecondBuild(Cell firstBuildCell, Cell secondBuildCell) {
        return true;
    }
}
