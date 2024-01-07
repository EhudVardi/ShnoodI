package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.Color;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;

public class GameDrawerBackgroundImage extends GameDrawer{

	public GameDrawerBackgroundImage(ShnoodIGame game, vector2d surfaceSize)
	{
		super(game, surfaceSize);
	}
	
	@Override
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		DrawGameBackgroundImage(gl, GLESHandler);
	}
}
