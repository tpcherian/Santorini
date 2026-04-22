package edu.cmu.santorini;

/**
 * Demeter God Card.
 *
 * Special rule: Your Worker may build one additional time, but NOT on the same space.
 *
 * Two hooks are overridden:
 *   - allowsSecondBuild() → returns true so Game enters OPTIONAL_ACTION phase.
 *   - isValidSecondBuild() → the second build CANNOT be on the same cell as the first.
 */
public class DemeterCard implements GodCard {

    @Override
    public boolean allowsSecondBuild() {
        return true; // always offer a second build
    }

    /**
     * Demeter's second build must be on a DIFFERENT cell from the first build.
     */
    @Override
    public boolean isValidSecondBuild(Cell firstBuildCell, Cell secondBuildCell) {
        return firstBuildCell != secondBuildCell;
    }
}
