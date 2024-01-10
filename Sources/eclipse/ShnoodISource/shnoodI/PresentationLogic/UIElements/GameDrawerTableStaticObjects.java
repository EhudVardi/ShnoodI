package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.Vector2d;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;

public class GameDrawerTableStaticObjects extends GameDrawer {

	public GameDrawerTableStaticObjects(UILayer parentController,
			Vector2d Location, float Direction, ShnoodIGame game,
			Vector2d surfaceSize) {
		super(parentController, Location, Direction, game, surfaceSize);
	}

	@Override
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		DrawGameWalls(gl, GLESHandler, gameContextObject);
		DrawGamePots(gl, GLESHandler, gameContextObject);
	}
}
