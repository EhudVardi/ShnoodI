package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.IDrawMyself;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;

public class GameDrawer implements IDrawMyself{

	public ShnoodIGame mGame;

	public GameDrawer(ShnoodIGame game)
	{
		this.mGame = game;
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { }
	
	
}
