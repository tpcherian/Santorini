package edu.cmu.santorini;

import junit.framework.TestCase;

public class GameTest extends TestCase {

    private Game freshGame() {
        Game game = new Game();
        game.placeWorker("A1", new Position(1, 1));
        game.placeWorker("A2", new Position(1, 3));
        game.placeWorker("B1", new Position(3, 1));
        game.placeWorker("B2", new Position(3, 3));
        return game;
    }

    public void testCannotPlaceOnOccupiedField() {
        Game game = new Game();
        game.placeWorker("A1", new Position(0, 0));

        try {
            game.placeWorker("A2", new Position(0, 0));
            fail("Expected exception for occupied field.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    public void testTurnOrderSelectMoveBuild() {
        Game game = freshGame();

        game.selectWorker("A1");

        
        try {
            game.build(new Position(0, 0), BuildType.BLOCK);
            fail("Should not build before moving.");
        } catch (IllegalStateException e) {
            // correct
        }

        game.moveSelectedWorker(new Position(0, 1));

        
        try {
            game.selectWorker("A2");
            fail("Should not select before building.");
        } catch (IllegalStateException e) {
            // correct
        }

        game.build(new Position(0, 2), BuildType.BLOCK);

        assertEquals(Player.PLAYER2, game.getCurrentPlayer());
    }

    public void testMoveMustBeAdjacent() {
        Game game = freshGame();
        game.selectWorker("A1");

        try {
            game.moveSelectedWorker(new Position(4, 4));
            fail("Expected exception for non-adjacent move.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }
    public void testCannotBuildDomeUnlessLevel3() {
    Game game = freshGame();
    game.selectWorker("A1");
    game.moveSelectedWorker(new Position(0, 1));

    try {
        game.build(new Position(0, 2), BuildType.DOME); // level is 0
        fail("Expected exception: dome only allowed on level 3.");
    } catch (IllegalArgumentException e) {
        // correct
    }
}

public void testCannotMoveUpMoreThanOneLevel() {
    Game game = freshGame();

    // Manually raise a destination field to level 2
    // Choose a free field that A1 can move to: from (1,1) -> (0,1) is adjacent and free
    game.getGrid().buildBlock(new Position(0, 1)); // level 1
    game.getGrid().buildBlock(new Position(0, 1)); // level 2

    game.selectWorker("A1");

    // A1 is at (1,1) which is level 0; moving to level 2 should fail
    try {
        game.moveSelectedWorker(new Position(0, 1));
        fail("Expected exception: cannot climb more than 1 level.");
    } catch (IllegalArgumentException e) {
        // correct
    }
}

public void testWinByMovingOntoLevel3() {
    Game game = freshGame();

    // We'll make a path of towers next to each other so A1 can climb 0->1->2->3 over turns.
    // A1 starts at (1,1).
    Position lvl1 = new Position(0, 1); // adjacent to (1,1)
    Position lvl2 = new Position(0, 2); // adjacent to lvl1
    Position lvl3 = new Position(0, 3); // adjacent to lvl2

    // Build the staircase: level 1, 2, 3 (no domes)
    game.getGrid().buildBlock(lvl1); // level 1

    game.getGrid().buildBlock(lvl2); // level 1
    game.getGrid().buildBlock(lvl2); // level 2

    game.getGrid().buildBlock(lvl3); // level 1
    game.getGrid().buildBlock(lvl3); // level 2
    game.getGrid().buildBlock(lvl3); // level 3

    // Turn 1 (PLAYER1): move to level 1, then build somewhere harmless
    game.selectWorker("A1");
    game.moveSelectedWorker(lvl1);
    game.build(new Position(1, 0), BuildType.BLOCK); // adjacent to (0,1)

    // Turn 2 (PLAYER2): make any legal move+build just to advance turn
    game.selectWorker("B1");
    game.moveSelectedWorker(new Position(2, 1));      // from (3,1) to (2,1)
    game.build(new Position(2, 0), BuildType.BLOCK);  // adjacent to (2,1)

    // Turn 3 (PLAYER1): move to level 2
    game.selectWorker("A1");
    game.moveSelectedWorker(lvl2);
    game.build(new Position(1, 2), BuildType.BLOCK);  // adjacent to (0,2)

    // Turn 4 (PLAYER2): any legal move+build again
    game.selectWorker("B1");
    game.moveSelectedWorker(new Position(1, 1));      // from (2,1) to (1,1) is fine if empty
    game.build(new Position(2, 2), BuildType.BLOCK);

    // Turn 5 (PLAYER1): move to level 3 and win
    game.selectWorker("A1");
    game.moveSelectedWorker(lvl3);

    assertEquals(Player.PLAYER1, game.getWinner());
    assertTrue(game.isFinished());
}

public void testCannotMoveOntoDome() {
    Game game = freshGame();

    // Make (0,1) into level 3 + dome
    game.getGrid().buildBlock(new Position(0, 1));
    game.getGrid().buildBlock(new Position(0, 1));
    game.getGrid().buildBlock(new Position(0, 1));
    game.getGrid().buildDome(new Position(0, 1));

    game.selectWorker("A1");

    try {
        game.moveSelectedWorker(new Position(0, 1));
        fail("Expected exception: cannot move onto a dome.");
    } catch (IllegalArgumentException e) {
        // correct
    }
}
}