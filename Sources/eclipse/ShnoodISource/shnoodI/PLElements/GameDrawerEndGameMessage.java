package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.Color;

import shnoodI.Common.Player;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;

public class GameDrawerEndGameMessage extends GameDrawer{

	public GameDrawerEndGameMessage(UIElementNode parentController, vector2d Location, float Direction, ShnoodIGame game, vector2d surfaceSize)
	{
		super(parentController, Location, Direction, game, surfaceSize);
	}
	
	@Override
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		//DrawGameEndResultText(gl, GLESHandler, gameContextObject);
		
		
		if (gameContextObject.turnQueue.Count() == 2)
		{
			
			//draw winner text
			Player winner = gameContextObject.turnQueue.GetWinner();
			String text = winner.Name + " wins the game!";
			float scale = 2f;
			//GLESHandler.drawGLESText(gl, text, scale, (int)(((int)this.mSurfaceSize.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)this.mSurfaceSize.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2) , Color.YELLOW);
			
			GameDrawerText sdf = new GameDrawerText(this, this.Location, this.Direction, gameContextObject, surfaceSizeContextObject, text, scale, Color.YELLOW);
			sdf.draw(gl, GLESHandler);
		}
		else if (gameContextObject.turnQueue.Count() == 1)
		{
			//draw winner text
			int Score =  gameContextObject.turnQueue.Current().Score;
			String text = "Nice! You've earned " + Score + " points.";
			float scale = 1.5f;
			//GLESHandler.drawGLESText(gl, text, scale, (int)(((int)this.mSurfaceSize.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)this.mSurfaceSize.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2) , Color.YELLOW);
			
			GameDrawerText sdf = new GameDrawerText(this, this.Location, this.Direction, gameContextObject, surfaceSizeContextObject, text, scale, Color.RED);
			sdf.draw(gl, GLESHandler);
		}
		
	}
}
