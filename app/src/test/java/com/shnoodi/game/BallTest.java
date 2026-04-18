package com.shnoodi.game;

import com.shnoodi.game.common.enums.BallState;
import com.shnoodi.game.common.gameobjects.Ball;
import com.shnoodi.game.common.gameobjects.BallPhysics;
import org.junit.Test;
import static org.junit.Assert.*;

public class BallTest {

    @Test
    public void ball_extendsBallPhysics() {
        assertTrue(new Ball() instanceof BallPhysics);
    }

    @Test
    public void mergeWith_addsMassAndHealth_andMarksDead() {
        Ball b1 = new Ball();
        b1.Mass = 2.0;
        b1.Health = 10;

        Ball b2 = new Ball();
        b2.Mass = 3.0;
        b2.Health = 5;
        b2.State = BallState.Alive;

        b1.MergeWith(b2);

        assertEquals(5.0, b1.Mass, 1e-9);
        assertEquals(15, b1.Health);
        assertEquals(BallState.Dead, b2.State);
    }
}
