package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Interfaces.ITouchInput;
import android.view.MotionEvent;


public class GameControllerButtonRectangle extends GameControllerButton  implements IDrawMyself, ITouchInput{

	public vector2d Size;
	
	
	public GameControllerButtonRectangle(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, 
			vector2d Size)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		this.Size = Size;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{	
		vector2d tableButtomLeft = new vector2d(this.Location);
		vector2d tableTopRight = new vector2d(this.Location).Add(this.Size);

		if (GameController.inRectabgleRange(Ct, tableButtomLeft, tableTopRight))
		{
			return new vector2d();
		}
		else
		{
			return null;
		}
		
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { 
		//draw nothing
	}
	
}
