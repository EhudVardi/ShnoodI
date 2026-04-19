package com.shnoodi.game.logic;

import com.shnoodi.game.common.gameobjects.Ball;
import com.shnoodi.game.common.gameobjects.Table;
import com.shnoodi.game.common.gameobjects.TurnQueue;
import com.shnoodi.game.common.gameobjects.Wall;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.common.returnobjects.Collision;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.LinkedList;
import java.util.Vector;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class PhysicsEngineTest {

    @Test
    public void game_usesInjectedPhysicsEngine_forCollisionSearch() {
        IPhysicsEngine mockPhysics = Mockito.mock(IPhysicsEngine.class);

        Collision fakeCollision = new Collision();
        fakeCollision.TTC = 0.5;
        fakeCollision.closestHitBallIndex = -1;
        when(mockPhysics.timeToCollision(any(), any())).thenReturn(fakeCollision);

        ShnoodIGame game = new ShnoodIGame();
        game.table = new Table();
        game.table.balls = new Vector<>();
        game.table.walls = new Vector<>();
        game.table.pots = new Vector<>();
        game.turnQueue = new TurnQueue(new LinkedList<>());
        game.friction = 0.0;
        game.physics = mockPhysics;
        game.strategy = new SingleModeStrategy();
        game.currentCollision = new Collision();

        game.SearchForNextCollision();

        verify(mockPhysics, times(1)).timeToCollision(any(), any());
    }

    @Test
    public void timeToCollision_skipsStationaryBalls() {
        Vector<Ball> balls = new Vector<>();
        Vector<Wall>  walls = new Vector<>();

        Ball a = new Ball();
        a.Location = new Vector2d(100, 100);
        a.Speed    = new Vector2d(0, 0);
        a.Radious  = 10;
        a.Mass     = 1;

        Ball b = new Ball();
        b.Location = new Vector2d(200, 100);
        b.Speed    = new Vector2d(0, 0);
        b.Radious  = 10;
        b.Mass     = 1;

        balls.add(a);
        balls.add(b);

        Collision col = ShnoodIPhysics.timeToCollision(balls, walls);
        assertEquals(Integer.MAX_VALUE, (int) col.TTC);
    }
}
