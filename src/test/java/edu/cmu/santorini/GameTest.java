package edu.cmu.santorini;

import junit.framework.TestCase;

public class GameTest extends TestCase {

    private Game freshGame() {
        Game game = new Game();
        game.placeWorker("A1", 1, 1);
        game.placeWorker("A2", 1, 3);
        game.placeWorker("B1", 3, 1);
        game.placeWorker("B2", 3, 3);
        return game;
    }

    private Cell cell(Game game, int row, int col) {
        return game.getBoard().getCell(row, col);
    }

    public void testCannotPlaceOnOccupiedCell() {
        Game game = new Game();
        game.placeWorker("A1", 0, 0);

        try {
            game.placeWorker("A2", 0, 0);
            fail("Expected exception for occupied cell.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    public void testTurnOrderSelectMoveBuild() {
        Game game = freshGame();

        game.selectWorker("A1");

        try {
            game.build(0, 0);
            fail("Should not build before moving.");
        } catch (IllegalStateException e) {
            // correct
        }

        game.move(0, 1);

        try {
            game.selectWorker("A2");
            fail("Should not select before building.");
        } catch (IllegalStateException e) {
            // correct
        }

        game.build(0, 2);

        assertEquals("PLAYER2", game.getCurrentPlayer().getId());
    }

    public void testMoveMustBeAdjacent() {
        Game game = freshGame();
        game.selectWorker("A1");

        try {
            game.move(4, 4);
            fail("Expected exception for non-adjacent move.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    public void testCannotMoveUpMoreThanOneLevel() {
        Game game = freshGame();

        // Raise destination cell to height 2
        cell(game, 0, 1).addBlock();
        cell(game, 0, 1).addBlock();

        game.selectWorker("A1");

        try {
            game.move(0, 1);
            fail("Expected exception: cannot climb more than 1 level.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    public void testWinByMovingOntoLevel3() {
        Game game = freshGame();

        // Build staircase
        Cell lvl1 = cell(game, 0, 1);
        Cell lvl2 = cell(game, 0, 2);
        Cell lvl3 = cell(game, 0, 3);

        lvl1.addBlock();

        lvl2.addBlock();
        lvl2.addBlock();

        lvl3.addBlock();
        lvl3.addBlock();
        lvl3.addBlock();

        // Turn 1 - PLAYER1
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(1, 0);

        // Turn 2 - PLAYER2
        game.selectWorker("B1");
        game.move(2, 1);
        game.build(2, 0);

        // Turn 3 - PLAYER1
        game.selectWorker("A1");
        game.move(0, 2);
        game.build(1, 2);

        // Turn 4 - PLAYER2
        game.selectWorker("B1");
        game.move(1, 1);
        game.build(2, 2);

        // Turn 5 - PLAYER1 wins
        game.selectWorker("A1");
        game.move(0, 3);

        assertEquals("PLAYER1", game.getWinner().getId());
        assertTrue(game.isFinished());
    }

    public void testCannotMoveOntoDome() {
        Game game = freshGame();

        Cell domeCell = cell(game, 0, 1);
        domeCell.addBlock();
        domeCell.addBlock();
        domeCell.addBlock();
        domeCell.addDome();

        game.selectWorker("A1");

        try {
            game.move(0, 1);
            fail("Expected exception: cannot move onto a dome.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    public void testBuildAddsBlockWhenHeightLessThanThree() {
        Game game = freshGame();

        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 2);

        assertEquals(1, cell(game, 0, 2).getHeight());
        assertFalse(cell(game, 0, 2).hasDome());
    }

    public void testBuildAddsDomeWhenHeightIsThree() {
        Game game = freshGame();

        Cell target = cell(game, 0, 2);
        target.addBlock();
        target.addBlock();
        target.addBlock();

        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 2);

        assertTrue(target.hasDome());
    }

    public void testCannotBuildOnOccupiedCell() {
        Game game = freshGame();

        game.selectWorker("A1");
        game.move(0, 1);

        try {
            game.build(1, 3); // occupied by A2
            fail("Expected exception: cannot build on occupied cell.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    public void testCannotBuildOnDome() {
        Game game = freshGame();

        Cell target = cell(game, 0, 2);
        target.addBlock();
        target.addBlock();
        target.addBlock();
        target.addDome();

        game.selectWorker("A1");
        game.move(0, 1);

        try {
            game.build(0, 2);
            fail("Expected exception: cannot build on dome.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }
}