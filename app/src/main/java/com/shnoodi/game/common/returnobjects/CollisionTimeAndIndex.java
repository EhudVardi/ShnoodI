package com.shnoodi.game.common.returnobjects;

public class CollisionTimeAndIndex {
	public double TTC;
	public int CollideWith;

	public CollisionTimeAndIndex() {
		reset();
	}

	public void reset() {
		this.TTC = Integer.MAX_VALUE;
		this.CollideWith = -1;
	}
}
