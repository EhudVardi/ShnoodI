package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.Color;

import shnoodI.Common.Ball;
import shnoodI.Common.Pot;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;

public class GameDrawerTableDynamicObjects extends GameDrawer{

	public GameDrawerTableDynamicObjects(ShnoodIGame game, vector2d surfaceSize)
	{
		super(game, surfaceSize);
	}
	
	@Override
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {

		DrawGameBalls(gl, GLESHandler, mGame);
		DrawGameBallsPoints(gl, GLESHandler, mGame);
	}


}
