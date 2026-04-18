package com.shnoodi.game.logic;

import com.shnoodi.game.common.gameobjects.Ball;
import com.shnoodi.game.common.gameobjects.Wall;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.common.returnobjects.Collision;
import com.shnoodi.game.common.returnobjects.CollisionBallToBallReaction;
import java.util.Vector;

public class PhysicsEngine implements IPhysicsEngine {

    @Override
    public Collision timeToCollision(Vector<Ball> balls, Vector<Wall> walls) {
        return ShnoodIPhysics.timeToCollision(balls, walls);
    }

    @Override
    public CollisionBallToBallReaction collisionWithBallReaction(Ball b1, Ball b2) {
        return ShnoodIPhysics.CollisionWithBallReaction(b1, b2);
    }

    @Override
    public Vector2d collisionWithWallReaction(Ball b, Vector2d wallNormal) {
        return ShnoodIPhysics.CollisionWithWallReaction(b, wallNormal);
    }

    @Override
    public Vector2d collisionWithPointReaction(Ball b, Vector2d pointVector) {
        return ShnoodIPhysics.CollisionWithPointReaction(b, pointVector);
    }

    @Override
    public Boolean movingToPoint(Ball b, Vector2d p) {
        return ShnoodIPhysics.MovingToPoint(b, p);
    }
}
