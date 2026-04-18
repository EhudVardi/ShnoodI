package com.shnoodi.game.common.gameobjects;

import com.shnoodi.game.common.constants.Values;
import com.shnoodi.game.common.enums.BallState;
import com.shnoodi.game.common.enums.BallType;
import com.shnoodi.game.common.geometry.Vector2d;

public class Ball extends BallPhysics {
    private int colorIndex = 1;

    // --- game-rule state ---
    public int Health;
    public int Color;
    public BallState State;
    public BallType Type;
    public Boolean IsInvincible;

    public Ball(Ball b) {
        this.Location = new Vector2d(b.Location);
        this.Speed = new Vector2d(b.Speed);
        this.SpeedP = new Vector2d(b.SpeedP);
        this.Radious = b.Radious;
        this.Mass = b.Mass;
        this.Health = b.Health;
        this.Color = b.Color;
        this.State = b.State;
        this.Type = b.Type;
        this.IsInvincible = b.IsInvincible;
    }

    public Ball() {}

    public void nextColor() {
        colorIndex = (colorIndex + 1) % Values.Colors.length;
        this.Color = Values.Colors[colorIndex];
    }

    public void MergeWith(Ball b2) {
        this.Mass += b2.Mass;
        this.Health += b2.Health;
        b2.State = BallState.Dead;
    }
}
