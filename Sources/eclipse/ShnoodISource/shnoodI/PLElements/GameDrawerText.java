package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.Color;

import shnoodI.Common.Ball;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.CollisionTimeAndIndex;
import shnoodI.Common.Constants;
import shnoodI.Common.Player;
import shnoodI.Common.Pot;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;

public class GameDrawerText extends GameDrawer{

	public String Text;
	public float Scale;
	public int Color;
	
	public GameDrawerText(UIElementNode parentController, vector2d Location, float Direction, ShnoodIGame game, vector2d surfaceSize, String Text, float Scale, int Color)
	{
		super(parentController, Location, Direction, game, surfaceSize);
		this.Text = Text;
		this.Scale = Scale;
		this.Color = Color;
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		GLESHandler.drawGLESText(gl, this.Text, this.Scale, (int)this.Location.X - GLESHandler.font.GetTextLength(this.Text) / 2, (int)this.Location.Y - GLESHandler.font.GetTextHeight() / 2, this.Color);
	}
	
}
