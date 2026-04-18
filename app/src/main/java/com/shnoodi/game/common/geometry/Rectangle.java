package com.shnoodi.game.common.geometry;

import android.graphics.RectF;

public class Rectangle extends RectF {

	public Rectangle(float left, float top, float right, float bottom) {
		super(left, top, right, bottom);
	}

	public float getNormalAxisLeft() {
		return this.left;
	}

	public float getNormalAxisButtom() {
		return this.top;
	}

	public float getNormalAxisRight() {
		return this.right;
	}

	public float getNormalAxisTop() {
		return this.bottom;
	}
}
