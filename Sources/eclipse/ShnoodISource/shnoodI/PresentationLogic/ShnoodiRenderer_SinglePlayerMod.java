package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Player;
import shnoodI.Common.PlayerSingle;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIGame;
import android.content.Context;
import android.graphics.Color;

public	class ShnoodiRenderer_SinglePlayerMod extends ShnoodiRenderer{
	
	PlayerSingle SinglePlayer;
	
	
	public ShnoodiRenderer_SinglePlayerMod(GL10 gl, Context context, float width, float height)
	{
		super(gl, context, width, height);
		
		SinglePlayer = new PlayerSingle("Single Player", 0, Color.YELLOW);
		
	}
	
	
	
	@Override
	protected void DrawGameEndResultText(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		//draw winner text
		int Score = SinglePlayer.getScore(game.turnQueue.getPlayersAsArray());
		
		String text = "Nice! You've earned " + Score + " points.";
		float scale = 1.5f;
		GLESHandler.drawGLESText(gl, text, scale, (int)(((int)this.SurfaceSize.X - (int)(GLESHandler.font.GetTextLength(text) * scale)) / 2), (int)(((int)this.SurfaceSize.Y - (int)(GLESHandler.font.GetTextHeight() * scale)) / 2) , Color.YELLOW);
	}



	
	@Override
	protected void DrawGameScoreBoard(GL10 gl, ShnoodIHandlerGLES GLESHandler, ShnoodIGame game) {
		
		int Score = SinglePlayer.getScore(game.turnQueue.getPlayersAsArray());
		
		String text = "Single Player : Score " + Score;
		
		int x1 = ((int)this.SurfaceSize.X  - GLESHandler.font.GetTextLength(String.valueOf(Score))) / 2;
		int y1 = (int)this.SurfaceSize.Y - GLESHandler.font.GetTextHeight();
		
		GLESHandler.drawGLESText(gl, text, 1.0f, x1, y1, Color.BLACK);
		

	}
}
