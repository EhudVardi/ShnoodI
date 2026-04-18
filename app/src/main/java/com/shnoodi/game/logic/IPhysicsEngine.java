package com.shnoodi.game.logic;

import com.shnoodi.game.common.gameobjects.Ball;
import com.shnoodi.game.common.gameobjects.Wall;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.common.returnobjects.Collision;
import com.shnoodi.game.common.returnobjects.CollisionBallToBallReaction;
import java.util.Vector;

public interface IPhysicsEngine {
    Collision timeToCollision(Vector<Ball> balls, Vector<Wall> walls);
    CollisionBallToBallReaction collisionWithBallReaction(Ball b1, Ball b2);
    Vector2d collisionWithWallReaction(Ball b, Vector2d wallNormal);
    Vector2d collisionWithPointReaction(Ball b, Vector2d pointVector);
    Boolean movingToPoint(Ball b, Vector2d p);
}
