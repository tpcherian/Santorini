package edu.cmu.santorini;

/**
 * Pan God Card.
 *
 * Special rule: You also win if your Worker moves DOWN two or more levels.
 *
 * Only one hook needs to be overridden: checkExtraWinCondition.
 * All other game behavior is exactly standard.
 */
public class PanCard implements GodCard {

    /**
     * Pan wins if the worker moved DOWN by 2 or more levels.
     * For example: moving from a level-2 tower to a level-0 ground triggers a win.
     */
    @Override
    public boolean checkExtraWinCondition(Worker worker, Cell sourceCell, Cell targetCell) {
        int levelDrop = sourceCell.getHeight() - targetCell.getHeight();
        return levelDrop >= 2;
    }
}
