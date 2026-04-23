package edu.cmu.santorini;

import junit.framework.TestCase;

/**
 * Tests for the four GodCard implementations and their integration with Game.
 *
 * Test structure:
 *  - Unit tests: test each card's hook behaviour in isolation.
 *  - Integration tests: play through scenarios using Game with a card assigned.
 *
 * We follow the same JUnit 3 style as GameTest (extends TestCase, test* methods).
 */
public class GodCardTest extends TestCase {

    // ── Shared helpers ─────────────────────────────────────────────────────────

    /** Creates a game with all four workers placed but no god cards assigned. */
    private Game freshGame() {
        Game game = new Game();
        game.placeWorker("A1", 1, 1);
        game.placeWorker("A2", 1, 3);
        game.placeWorker("B1", 3, 1);
        game.placeWorker("B2", 3, 3);
        return game;
    }

    /** Creates a game with PLAYER1 holding the given card. */
    private Game gameWithCard(GodCard card) {
        Game game = freshGame();
        game.setGodCard("PLAYER1", card);
        return game;
    }

    private Cell cell(Game game, int row, int col) {
        return game.getBoard().getCell(row, col);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PAN
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Pan wins when their worker drops 2 or more levels.
     * A1 staircases up to level-2 via a level-1 step, then jumps to ground.
     */
    public void testPanWinsByDroppingTwoLevels() {
        Game game = gameWithCard(new PanCard());

        // Raise (0,1) to height 1 and (0,2) to height 2 as a staircase
        cell(game, 0, 1).addBlock();
        cell(game, 0, 2).addBlock();
        cell(game, 0, 2).addBlock();

        // PLAYER1 Turn 1: A1 (1,1) → (0,1) [height 1], build nearby
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(1, 0);

        // PLAYER2 Turn 1: filler
        game.selectWorker("B1");
        game.move(4, 1);
        game.build(4, 0);

        // PLAYER1 Turn 2: A1 (0,1) height-1 → (0,2) height-2, build adjacent
        game.selectWorker("A1");
        game.move(0, 2);
        game.build(1, 1);

        // PLAYER2 Turn 2: filler
        game.selectWorker("B1");
        game.move(3, 1);
        game.build(4, 2);

        // PLAYER1 Turn 3: A1 at (0,2) height-2 jumps to (1,2) height-0 → drop of 2 → Pan wins!
        game.selectWorker("A1");
        game.move(1, 2);

        assertTrue("Pan should win by dropping 2 levels", game.isFinished());
        assertEquals("PLAYER1", game.getWinner().getId());
    }

    /** Pan does NOT win when dropping only 1 level. */
    public void testPanDoesNotWinWithOneLevelDrop() {
        Game game = gameWithCard(new PanCard());

        // Raise (0,1) to height 1
        cell(game, 0, 1).addBlock();

        // PLAYER1: A1 (1,1) → (0,1) height-1, build nearby
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);

        // PLAYER2: filler
        game.selectWorker("B1");
        game.move(4, 1);
        game.build(4, 0);

        // PLAYER1: A1 from (0,1) height-1 → (1,0) height-0: only a 1-level drop, no win
        game.selectWorker("A1");
        game.move(1, 0);

        assertFalse("Pan should NOT win on a 1-level drop", game.isFinished());
        assertNull(game.getWinner());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DEMETER
    // ══════════════════════════════════════════════════════════════════════════

    /** Demeter enters OPTIONAL_ACTION phase after the first build. */
    public void testDemeterEntersOptionalPhaseAfterBuild() {
        Game game = gameWithCard(new DemeterCard());
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);

        assertEquals(Game.Phase.OPTIONAL_ACTION, game.getPhase());
    }

    /** Demeter's second build succeeds on a different cell. */
    public void testDemeterCanBuildOnDifferentCell() {
        Game game = gameWithCard(new DemeterCard());
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);            // first build at (0,0)
        game.buildSecond(1, 0);      // second build at (1,0) — different cell

        assertEquals(1, cell(game, 0, 0).getHeight());
        assertEquals(1, cell(game, 1, 0).getHeight());
        assertEquals(Game.Phase.MUST_SELECT, game.getPhase());
        assertEquals("PLAYER2", game.getCurrentPlayer().getId());
    }

    /** Demeter cannot build twice on the same cell. */
    public void testDemeterCannotBuildOnSameCell() {
        Game game = gameWithCard(new DemeterCard());
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);

        try {
            game.buildSecond(0, 0);
            fail("Demeter should not allow a second build on the same cell.");
        } catch (IllegalArgumentException e) {
            // correct
        }

        assertEquals(Game.Phase.OPTIONAL_ACTION, game.getPhase());
    }

    /** Demeter can skip the second build with pass(). */
    public void testDemeterCanSkipSecondBuild() {
        Game game = gameWithCard(new DemeterCard());
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);
        game.pass();

        assertEquals("PLAYER2", game.getCurrentPlayer().getId());
        assertEquals(Game.Phase.MUST_SELECT, game.getPhase());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // HEPHAESTUS
    // ══════════════════════════════════════════════════════════════════════════

    /** Hephaestus enters OPTIONAL_ACTION phase after the first build. */
    public void testHephaestusEntersOptionalPhaseAfterBuild() {
        Game game = gameWithCard(new HephaestusCard());
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);

        assertEquals(Game.Phase.OPTIONAL_ACTION, game.getPhase());
    }

    /** Hephaestus can build a second block on the SAME cell (height 0→2). */
    public void testHephaestusCanBuildTwiceOnSameCell() {
        Game game = gameWithCard(new HephaestusCard());
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);       // height 0→1
        game.buildSecond(0, 0); // height 1→2

        assertEquals(2, cell(game, 0, 0).getHeight());
        assertFalse("Should not be a dome", cell(game, 0, 0).hasDome());
        assertEquals("PLAYER2", game.getCurrentPlayer().getId());
    }

    /** Hephaestus cannot build the optional second block on a different cell. */
    public void testHephaestusCannotBuildOnDifferentCell() {
        Game game = gameWithCard(new HephaestusCard());
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);

        try {
            game.buildSecond(0, 2);
            fail("Hephaestus must build the second block on the same cell.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    /** Hephaestus cannot place a dome as the optional second build. */
    public void testHephaestusCannotPlaceDomeAsSecondBuild() {
        Game game = gameWithCard(new HephaestusCard());

        // Pre-raise (0,0) to height 2 so the first build brings it to 3
        cell(game, 0, 0).addBlock();
        cell(game, 0, 0).addBlock();

        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);       // 2→3 (first build allowed)

        try {
            game.buildSecond(0, 0); // would add a dome — Hephaestus forbids this
            fail("Hephaestus should not allow a dome as the second build.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MINOTAUR
    // ══════════════════════════════════════════════════════════════════════════

    /** Minotaur can move into an opponent's cell, pushing them straight back. */
    public void testMinotaurPushesOpponent() {
        // A1 at (2,0), B1 at (2,1), push target (2,2) empty.
        Game game = new Game();
        game.setGodCard("PLAYER1", new MinotaurCard());
        game.placeWorker("A1", 2, 0);
        game.placeWorker("A2", 0, 0);
        game.placeWorker("B1", 2, 1);
        game.placeWorker("B2", 4, 4);

        game.selectWorker("A1");
        game.move(2, 1);    // Minotaur pushes B1 from (2,1) to (2,2)

        assertEquals("A1", cell(game, 2, 1).getOccupant().getId());
        assertEquals("B1", cell(game, 2, 2).getOccupant().getId());
        assertNull(cell(game, 2, 0).getOccupant());
    }

    /** Minotaur cannot push an opponent to an occupied cell. */
    public void testMinotaurCannotPushToOccupiedCell() {
        Game game = new Game();
        game.setGodCard("PLAYER1", new MinotaurCard());
        game.placeWorker("A1", 2, 0);
        game.placeWorker("A2", 2, 2);   // blocks the push target
        game.placeWorker("B1", 2, 1);
        game.placeWorker("B2", 4, 4);

        game.selectWorker("A1");

        try {
            game.move(2, 1);
            fail("Minotaur should not push into an occupied cell.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    /** Minotaur cannot push an opponent off the board. */
    public void testMinotaurCannotPushOffBoard() {
        Game game = new Game();
        game.setGodCard("PLAYER1", new MinotaurCard());
        // A1 at (2,3), B1 at (2,4) — push target (2,5) is off-board
        game.placeWorker("A1", 2, 3);
        game.placeWorker("A2", 0, 0);
        game.placeWorker("B1", 2, 4);
        game.placeWorker("B2", 4, 0);

        game.selectWorker("A1");

        try {
            game.move(2, 4);
            fail("Minotaur should not push a worker off the board.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    /** Minotaur cannot push its OWN worker. */
    public void testMinotaurCannotPushOwnWorker() {
        Game game = new Game();
        game.setGodCard("PLAYER1", new MinotaurCard());
        game.placeWorker("A1", 2, 0);
        game.placeWorker("A2", 2, 1);   // own worker in target cell
        game.placeWorker("B1", 4, 4);
        game.placeWorker("B2", 4, 3);

        game.selectWorker("A1");

        try {
            game.move(2, 1);
            fail("Minotaur should not be able to push its own worker.");
        } catch (IllegalArgumentException e) {
            // correct
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // INTEGRATION — base game works correctly without any god card
    // ══════════════════════════════════════════════════════════════════════════

    /** Without a god card, build goes straight to next player (no OPTIONAL_ACTION). */
    public void testNoGodCardSkipsOptionalPhase() {
        Game game = freshGame();
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0);

        assertEquals(Game.Phase.MUST_SELECT, game.getPhase());
        assertEquals("PLAYER2", game.getCurrentPlayer().getId());
    }

    /** Without a god card, pass() is rejected outside of OPTIONAL_ACTION. */
    public void testCannotPassWithoutOptionalPhase() {
        Game game = freshGame();
        game.selectWorker("A1");
        game.move(0, 1);
        game.build(0, 0); // turn ends immediately

        try {
            game.pass();
            fail("pass() should throw outside of OPTIONAL_ACTION phase.");
        } catch (IllegalStateException e) {
            // correct
        }
    }
}
