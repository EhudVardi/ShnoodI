package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import android.view.MotionEvent;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;
import shnoodI.Interfaces.ITouchInput;


public class GameControllerButtonText extends GameControllerButton{

	public String Text;
	
	ShnoodIHandlerGLES GLESHandler;
	
	public GameControllerButtonText(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, String Text, ShnoodIHandlerGLES GLESHandler)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		
		this.Text = Text;
		this.GLESHandler = GLESHandler;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		vector2d P1 = new vector2d(this.Location.X - GLESHandler.getFontTextWidth(Text) / 2f, this.Location.Y); 
		vector2d P2 = new vector2d(this.Location.X + GLESHandler.getFontTextWidth(Text) / 2f, this.Location.Y);
		
		double asd = inSegmentRange(Ct, P1, P2, GLESHandler.getFontTextHeight() / 2);
		if (asd != -1)
		{
			return new vector2d(asd, 0f);
		}
		else
		{
			return null;
		}
	}
	

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		GLESHandler.drawGLESText(gl, this.Text, 1.0f, (int)(this.Location.X - GLESHandler.getFontTextWidth(Text) / 2f), (int)(this.Location.Y - GLESHandler.getFontTextHeight() / 2f),  this.getCurrentButtonColor());
	}
	

}
