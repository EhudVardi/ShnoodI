package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;

public class GameDrawerEndGameMessage extends GameDrawer{

	public GameDrawerEndGameMessage(UILayer parentController, vector2d Location, float Direction, ShnoodIGame game, vector2d surfaceSize)
	{
		super(parentController, Location, Direction, game, surfaceSize);
	}
	
	@Override
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		DrawGameEndResultText(gl, GLESHandler, gameContextObject);
	}
}
