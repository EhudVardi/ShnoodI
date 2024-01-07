package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import android.view.MotionEvent;

import shnoodI.Common.IDrawMyself;
import shnoodI.Common.ITouchInput;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;


public class GameControllerButton extends GameController implements IDrawMyself, ITouchInput{

	public float Radious;
	
	
	public GameControllerButton(Texture Texture, vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTimeInSeconds, 
			float Radious)
	{
		super(Texture, Location, Direction, PressedColor, ReleasedColor, (long)((double)pressMinimunTimeInSeconds / shnoodI.Common.Constants.NANO_EPSILON));
		
		this.Radious = Radious;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		return GameController.inCircleRange(Ct, this.Location, this.Radious);
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		GLESHandler.drawGLESQuad(gl, (float)this.Location.X, (float)this.Location.Y, this.Direction, this.getCurrentButtonColor(), this.Radious * 2, this.Radious * 2, this.Texture);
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
