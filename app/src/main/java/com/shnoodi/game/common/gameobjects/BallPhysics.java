package com.shnoodi.game.common.gameobjects;

import com.shnoodi.game.common.geometry.Vector2d;

/** Physical state of a ball — position, velocity, size, mass.
 *  Game-rule state (Health, Color, BallState, BallType, IsInvincible) lives in Ball. */
public class BallPhysics {
    public Vector2d Location;
    public Vector2d Speed;
    public Vector2d SpeedP;
    public double Radious;
    public double Mass;
}
