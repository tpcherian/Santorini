package edu.cmu.santorini;

/**
 * Hephaestus God Card.
 *
 * Special rule: Your Worker may build one additional block (not a dome) on TOP of
 * the SAME space as the first build.
 *
 * Two hooks are overridden:
 *   - allowsSecondBuild() → returns true so Game enters OPTIONAL_ACTION phase.
 *   - isValidSecondBuild() → the second build MUST be on the same cell,
 *                            and that cell must not be at level 3 (no dome allowed).
 */
public class HephaestusCard implements GodCard {

    @Override
    public boolean allowsSecondBuild() {
        return true;
    }

    /**
     * Hephaestus: second build MUST target the same cell, and the cell must
     * not already be at height 3 (because that would place a dome, which is not
     * allowed by Hephaestus).
     */
    @Override
    public boolean isValidSecondBuild(Cell firstBuildCell, Cell secondBuildCell) {
        if (firstBuildCell != secondBuildCell) {
            return false; // must be the same cell
        }
        // After the first build, firstBuildCell.getHeight() was already incremented.
        // A second build on height-3 would add a dome, which Hephaestus forbids.
        return firstBuildCell.getHeight() < 3;
    }
}
