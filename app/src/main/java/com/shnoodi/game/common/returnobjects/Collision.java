package com.shnoodi.game.common.returnobjects;

public class Collision {
	public int closestHitBallIndex, hitWithBallWallWalltip, targetIndex;
	public double TTC;

	public Collision() {
		resetCollision();
	}

	public void resetCollision() {
		TTC = Integer.MAX_VALUE;
		closestHitBallIndex = -1;
		hitWithBallWallWalltip = -1; // ball=0|wall=1|walltip=2
		targetIndex = -1;
	}
}
