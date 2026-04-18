package com.shnoodi.game.presentationlogic.uielements;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.events.IDrawMyself;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;

public class UIElementNode implements IDrawMyself {

	public Vector2d Location;
	public float Direction;

	public UIElementNode(Vector2d Location, float Direction) {
		this.Location = Location;
		this.Direction = Direction;

	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {

	}

}
