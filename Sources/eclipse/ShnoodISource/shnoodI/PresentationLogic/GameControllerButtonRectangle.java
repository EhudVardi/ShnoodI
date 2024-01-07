package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import android.view.MotionEvent;

import shnoodI.Common.IDrawMyself;
import shnoodI.Common.ITouchInput;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;


public class GameControllerButtonRectangle extends GameControllerButton  implements IDrawMyself, ITouchInput{

	public vector2d Size;
	
	public vector2d LastCueLocToCtLoc;
	
	public GameControllerButtonRectangle(Texture Texture, vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, 
			vector2d Size)
	{
		super(Texture, Location, Direction, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		this.Size = Size;
		LastCueLocToCtLoc = null;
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
		//dont draw 
	}
	
	
	public void touchInput(MotionEvent e, vector2d alignedTouchPosition) {
		
		if (this.isPointIncontrollerRange(alignedTouchPosition) != null)
		{
			if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
			{
				this.PressButton();
			}
			else if (e.getAction() == MotionEvent.ACTION_UP)
			{
				this.ReleaseButton();
			}
		}
	}
}
