package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.Color;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;

public class GameDrawerScoreBoard extends GameDrawer{

	public GameDrawerScoreBoard(UIElementNode parentController, vector2d Location, float Direction, ShnoodIGame game, vector2d surfaceSize)
	{
		super(parentController, Location, Direction, game, surfaceSize);
	}
	
	@Override
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		DrawGameScoreBoard(gl, GLESHandler, gameContextObject);
	}
}
