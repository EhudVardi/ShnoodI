package com.shnoodi.game.common.events;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;

public interface IDrawMyself {
	public abstract void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler);
}