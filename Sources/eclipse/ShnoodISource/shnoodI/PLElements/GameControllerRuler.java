package shnoodI.PLElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Interfaces.ITouchInput;
import android.graphics.Color;
import android.view.MotionEvent;

public class GameControllerRuler extends GameController {

	public float Length;
	public float Width;
	public float Position; //0.0-1.0
	
	
	public GameControllerRuler(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Length, float Width)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime);
		
		this.Length = Length;
		this.Width = Width;
		resetRuler();
		
	}

	public void resetRuler() {
		this.Position = (float)shnoodI.Common.Constants.NANO_EPSILON;
	}

	
	public void ReleaseButton() {
		super.ReleaseButton();
		
		//resetRuler();
	}
	
	
	public int getCurrentRulerColor()
	{
		//get average color
		return Color.rgb((int)((float)Color.red(PressedColor) * Position + (float)Color.red(ReleasedColor) * (1f- Position)),
						 (int)(((float)Color.green(PressedColor) * Position + (float)Color.green(ReleasedColor) * (1f- Position))),
						 (int)(((float)Color.blue(PressedColor) * Position + (float)Color.blue(ReleasedColor) * (1f- Position)))
						);
	}
	
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		vector2d P1 = this.Location; 
		vector2d P2 = new vector2d(this.Location.X +  this.Length * Math.cos(this.Direction), this.Location.Y +  this.Length * Math.sin(this.Direction));
		
		double asd = inSegmentRange(Ct, P1, P2, this.Width);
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
		vector2d rv1 = this.Location;
		vector2d rv2 = (new vector2d(1,0)).RotateLeft(this.Direction).Scale(this.Length * this.Position).Add(rv1);

		GLESHandler.drawGLESQuad(gl, (float)rv1.X, (float)rv1.Y + this.Length / 2, this.Direction, this.ReleasedColor, this.Length, this.Width, this.Texture);
		GLESHandler.drawGLESArrowUsingLine(gl, rv1, rv2, 4f, this.getCurrentRulerColor(), this.Width, false, 0.5f);
		
	}
	
	public synchronized vector2d touchInput(MotionEvent e, vector2d touchPointAtNormalAxisAlign) {
		
		vector2d vectorFromRulerStart = super.touchInput(e, touchPointAtNormalAxisAlign);
		
		if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
		{
			if (vectorFromRulerStart != null)
			{
				this.Position = (float) (vectorFromRulerStart.X / this.Length);
			}
		}
		
		return vectorFromRulerStart;
	}

//	public void touchInput(MotionEvent e, vector2d alignedTouchPosition) {
//		
//		vector2d vectorFromRulerStart = this.isPointIncontrollerRange(alignedTouchPosition);
//		if (vectorFromRulerStart != null)
//		{
//			if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
//			{
//				this.Position = (float) (vectorFromRulerStart.X / this.Length);
//			}
//			else if (e.getAction() == MotionEvent.ACTION_UP)
//			{
//				this.PressButton();
//			}
//		}
//	}
}
