package com.shnoodi.game.logic;

import com.shnoodi.game.common.events.IEventListenerPlaySound;
import com.shnoodi.game.common.geometry.Vector2d;

public interface IGameFactory {
    ShnoodIGame initializeGameLogicObject(int initialHealthPointsPerBall,
            double friction, IEventListenerPlaySound soundListener);

    ShnoodIGame initializeGameObjects1Player(int rackSize, int ballSize,
            int unifieldstartHP, String p1Name, Vector2d surfaceSize, ShnoodIGame game);

    ShnoodIGame initializeGameObjects2Players(int rackSize, int ballSize,
            int unifieldstartHP, String p1Name, String p2Name,
            Vector2d surfaceSize, ShnoodIGame game);

    ShnoodIGame initializeGameObjectsShnoodI(int rackSize, int ballSize,
            int unifieldstartHP, String p1Name, Vector2d surfaceSize, ShnoodIGame game);
}
