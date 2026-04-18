package com.shnoodi.game.logic;

import com.shnoodi.game.common.constants.Values;
import com.shnoodi.game.common.gameobjects.Ball;
import com.shnoodi.game.common.gameobjects.Player;
import com.shnoodi.game.common.gameobjects.Table;
import com.shnoodi.game.common.gameobjects.TurnQueue;
import org.junit.Test;
import java.util.LinkedList;
import java.util.Vector;
import static org.junit.Assert.*;

public class StrategyTest {

    private ShnoodIGame minimalGame() {
        ShnoodIGame g = new ShnoodIGame();
        g.table = new Table();
        g.table.balls = new Vector<>();
        g.table.walls = new Vector<>();
        g.table.pots = new Vector<>();
        g.turnQueue = new TurnQueue(new LinkedList<>());
        return g;
    }

    // --- SingleModeStrategy ---

    @Test
    public void single_isGameEnded_true_whenNoOwnedBalls() {
        ShnoodIGame g = minimalGame();
        Player p = new Player("P1", 0, 0, new Vector<>());
        LinkedList<Player> q = new LinkedList<>();
        q.add(p);
        g.turnQueue = new TurnQueue(q);

        assertTrue(new SingleModeStrategy().isGameEnded(g));
    }

    @Test
    public void single_isGameEnded_false_whenPlayerHasBall() {
        ShnoodIGame g = minimalGame();
        Vector<Ball> owned = new Vector<>();
        owned.add(new Ball());
        Player p = new Player("P1", 0, 0, owned);
        LinkedList<Player> q = new LinkedList<>();
        q.add(p);
        g.turnQueue = new TurnQueue(q);

        assertFalse(new SingleModeStrategy().isGameEnded(g));
    }

    // --- MultiModeStrategy ---

    @Test
    public void multi_isGameEnded_true_whenEachColorHasOneOrZeroBalls() {
        ShnoodIGame g = minimalGame();
        Ball b1 = new Ball(); b1.Color = Values.Colors[0];
        Ball b2 = new Ball(); b2.Color = Values.Colors[1];
        Ball b3 = new Ball(); b3.Color = Values.Colors[2];
        g.table.balls.add(b1);
        g.table.balls.add(b2);
        g.table.balls.add(b3);

        assertTrue(new MultiModeStrategy().isGameEnded(g));
    }

    @Test
    public void multi_isGameEnded_false_whenOneColorHasMultipleBalls() {
        ShnoodIGame g = minimalGame();
        Ball b1 = new Ball(); b1.Color = Values.Colors[0];
        Ball b2 = new Ball(); b2.Color = Values.Colors[0];
        g.table.balls.add(b1);
        g.table.balls.add(b2);

        assertFalse(new MultiModeStrategy().isGameEnded(g));
    }

    // --- ShnoodIModeStrategy uses same end condition as Multi ---

    @Test
    public void shnoodI_isGameEnded_sameAsMulti() {
        ShnoodIGame g = minimalGame();
        Ball b1 = new Ball(); b1.Color = Values.Colors[0];
        Ball b2 = new Ball(); b2.Color = Values.Colors[0];
        g.table.balls.add(b1);
        g.table.balls.add(b2);

        assertFalse(new ShnoodIModeStrategy().isGameEnded(g));
    }
}
