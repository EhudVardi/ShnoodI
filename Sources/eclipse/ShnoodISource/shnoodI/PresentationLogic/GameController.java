package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import android.view.MotionEvent;

import shnoodI.Common.IDrawMyself;
import shnoodI.Common.ITouchInput;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;

public class GameController implements IDrawMyself, ITouchInput{
	
	//public ShnoodIHandlerGLES GLESHandler;
	
	public vector2d Location;
	public float Direction;
	public Boolean IsPressed;
	public int PressedColor;
	public int ReleasedColor;
	public long pressMinimunTime;
	public long MomentTimeStamp;
	public Texture Texture;
	
	public GameController(Texture Texture, vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime)
	{
		this.Location = Location;
		this.Direction = Direction;
		this.PressedColor = PressedColor;
		this.ReleasedColor = ReleasedColor;
		this.pressMinimunTime = pressMinimunTime;
		
		this.IsPressed = false;
		this.MomentTimeStamp = 0;
		this.Texture = Texture;
	}
	
	
	public void PressButton()
	{
		IsPressed = true;
		this.MomentTimeStamp = System.nanoTime();
	}
	
	public void ReleaseButton()
	{
		IsPressed = false;
	}
	
	public Boolean isButtonPressTimeOverMinimum()
	{
		//if pressed the button for "pressMinimunTime" nano seconds
		return (System.nanoTime() - this.MomentTimeStamp > this.pressMinimunTime);
	}
	
	public int getCurrentButtonColor()
	{
		if (IsPressed) return PressedColor;
		else return ReleasedColor;
	}
	
	public vector2d isPointIncontrollerRange()
	{
		return null;
	}
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {

	}
	

	public void touchInput(MotionEvent e, vector2d alignedTouchPosition) {
		
	}
	
	
	
	
	//static geometric methods
	
	public static vector2d inCircleRange(vector2d Ct, vector2d circleCenter, double circleRadious) {
		vector2d ans = vector2d.Sub(Ct, circleCenter);
		return ans.Length() < circleRadious ? ans : null;
	}

	public static double inSegmentRange(vector2d Ct,vector2d P1,vector2d P2, double segmentWidth) {

		vector2d P1Ct = vector2d.Sub(Ct, P1);
		vector2d P2Ct = vector2d.Sub(Ct, P2);

		vector2d P1P2n = vector2d.Sub(P2, P1).Normal();


		double distFromStartPerp = vector2d.Dot(P1P2n, P1Ct);
		double distFromEndPerp = vector2d.Dot(P1P2n, P2Ct);
		double distFromRulerLine = Math.abs(vector2d.Dot(vector2d.LeftPerp(P1P2n), P1Ct));
		Boolean inSegmentRange = distFromStartPerp > 0.0 && distFromEndPerp < 0.0  &&  distFromRulerLine < segmentWidth;

		if (inSegmentRange)
		{
			return distFromStartPerp;
		}
		else
		{
			return  -1;
		}
	}

	public static Boolean inRectabgleRange(vector2d Ct, vector2d tableButtomLeft, vector2d tableTopRight) {
		return vector2d.vectorInRectangle(Ct, tableButtomLeft, tableTopRight);
	}

	//


	
}
