package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.ITouchInput;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;


public class GameControllerButtonText extends GameControllerButton implements ITouchInput{

	public String Text;
	
	public GameControllerButtonText(Texture Texture, vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, String Text)
	{
		super(Texture, Location, Direction, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		
		this.Text = Text;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct, float textNormalScaleHeight, float textNormalScaleLength)
	{
		return new vector2d(inSegmentRange(Ct, new vector2d(this.Location.X, this.Location.Y + textNormalScaleHeight / 2f * this.Radious) , new vector2d(this.Location.X + textNormalScaleLength, this.Location.Y + textNormalScaleHeight / 2f), textNormalScaleHeight / 2f), 0f);
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		GLESHandler.drawGLESText(gl, this.Text, this.Radious, (int)this.Location.X, (int)this.Location.Y, this.getCurrentButtonColor());
	}
	
	
}
