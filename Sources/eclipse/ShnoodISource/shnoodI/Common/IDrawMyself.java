package shnoodI.Common;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;

public interface IDrawMyself {

	public abstract void draw(GL10 gl, Texture texture, ShnoodIHandlerGLES GLESHandler);

}