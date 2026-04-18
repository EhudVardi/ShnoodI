package com.shnoodi.game.logic;

import com.shnoodi.game.common.gameobjects.Table;
import com.shnoodi.game.common.gameobjects.TurnQueue;
import com.shnoodi.game.common.returnobjects.Collision;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.LinkedList;
import java.util.Vector;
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
}
