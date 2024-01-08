package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;


public class GameControllerButtonText extends GameControllerButton{

	public String Text;
	
	ShnoodIHandlerGLES GLESHandlercontextObject;
	
	public GameControllerButtonText(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, String Text, ShnoodIHandlerGLES GLESHandler)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		
		this.Text = Text;
		this.GLESHandlercontextObject = GLESHandler;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		vector2d P1 = new vector2d(this.Location.X - GLESHandlercontextObject.getFontTextWidth(Text) / 2f, this.Location.Y); 
		vector2d P2 = new vector2d(this.Location.X + GLESHandlercontextObject.getFontTextWidth(Text) / 2f, this.Location.Y);
		
		double asd = inSegmentRange(Ct, P1, P2, GLESHandlercontextObject.getFontTextHeight() / 2);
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
		GLESHandler.drawGLESText(gl, (int)(this.Location.X - GLESHandler.getFontTextWidth(Text) / 2f), (int)(this.Location.Y - GLESHandler.getFontTextHeight() / 2f), this.Text, 1.0f,  this.getCurrentButtonColor());
	}
	

}
