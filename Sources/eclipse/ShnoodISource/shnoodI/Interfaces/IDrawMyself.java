package shnoodI.Interfaces;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.GLES.ShnoodIHandlerGLES;

public interface IDrawMyself {

	public abstract void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler);

}