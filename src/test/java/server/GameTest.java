package server;

import org.junit.Test;
import static org.junit.Assert.*;

public class GameTest {
    private final Game game = new Game();

    private int active() {
        return game.state(0).turn() == game.state(0).mark() ? 0 : 1;
    }

    @Test public void rejectsInvalidMoves() {
        game.move(0, 0);
        assertEquals("         ", game.state(0).board());
        game.start();
        assertNotEquals(game.state(0).mark(), game.state(1).mark());
        var before = game.state(0);
        game.move(1 - active(), 0);
        game.move(active(), -1);
        game.move(active(), 9);
        assertEquals(before, game.state(0));
        game.move(active(), 0);
        var after = game.state(0);
        game.move(active(), 0);
        assertEquals(after, game.state(0));
    }

    @Test public void locksBoardAfterWin() {
        game.start();
        char starter = game.state(0).turn();
        for (int cell : new int[]{0,1,4,2,8}) game.move(active(), cell);
        var end = game.state(0);
        assertEquals(starter + " wins!", end.status());
        game.move(0, 5);
        game.move(1, 5);
        assertEquals(end, game.state(0));
    }

    @Test public void draw() {
        game.start();
        for (int cell : new int[]{0,1,2,4,3,5,7,6,8}) game.move(active(), cell);
        assertEquals("Draw", game.state(1).status());
        assertEquals(' ', game.state(0).turn());
    }
}
