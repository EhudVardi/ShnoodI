package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;
import android.graphics.Color;
import android.view.MotionEvent;

public class GameControllerRuler extends GameController {

	public float Length;
	public float Width;
	public float Position; //0.0-1.0
	public int maxIndex; //describes a series of N numbers for 0 to maxIndex
	
	
	public GameControllerRuler(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Length, float Width, int maxIndex)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime);
		
		this.Length = Length;
		this.Width = Width;
		this.maxIndex = maxIndex;
		resetRuler();
		
	}

	public int getIndex()
	{
		return (int)(Position * (float)maxIndex);
	}
	
	public void setIndex(int newIndex)
	{
		//must be below maxIndex
		Position = (float)newIndex / (float)maxIndex;
	}
	
	public void resetRuler() {
		this.Position = (float)shnoodI.Common.Constants.Constants.NANO_EPSILON;
	}

	public vector2d findCenterOfRuler()
	{
		return new vector2d(this.Location.X + this.Length * Math.cos(this.Direction) / 2f, this.Location.Y + this.Length * Math.sin(this.Direction) / 2f);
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

		vector2d center = findCenterOfRuler();
		
		GLESHandler.drawGLESQuad(gl, (float)center.X, (float)center.Y, this.Length, this.Width, this.Direction, this.ReleasedColor, this.Texture);
		GLESHandler.drawGLESArrowUsingLine(gl, rv1, rv2, 4f, this.getCurrentRulerColor(), this.Width, false, 0.5f);
		
	}
	
	public synchronized vector2d touchInput(MotionEvent e, vector2d surfaceSize) {
		
		vector2d vectorFromRulerStart = super.touchInput(e, surfaceSize);
		
		if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
		{
			if (vectorFromRulerStart != null)
			{
				this.Position = (float) (vectorFromRulerStart.X / this.Length);
			}
		}
		
		return vectorFromRulerStart;
	}
	
	
}
