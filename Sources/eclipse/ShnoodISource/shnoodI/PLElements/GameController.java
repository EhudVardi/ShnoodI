package shnoodI.PLElements;

import java.util.EventListener;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;
import shnoodI.Interfaces.EventClassGameController;
import shnoodI.Interfaces.EventClassPlaySound;
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Interfaces.IEventListenerPlaySound;
import shnoodI.Interfaces.IEventListenerPressButton;
import shnoodI.Interfaces.IEventListenerPressingButton;
import shnoodI.Interfaces.IEventListenerReleaseButton;
import shnoodI.Interfaces.ITouchInput;
import android.view.MotionEvent;
import android.widget.Button;

public class GameController extends UIElementNode implements IDrawMyself, ITouchInput{
	
	//public ShnoodIHandlerGLES GLESHandler;
	
	public vector2d Location;
	public float Direction;
	
	public Boolean isInteractive;
	public Boolean IsPressed;
	public int PressedColor;
	public int ReleasedColor;
	
	public long pressMinimunTime;
	public long MomentTimeStamp;
	
	public Texture Texture;
	
	public vector2d lastTouchPointAtNormalAxisAlign;
	
	public GameController(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime)
	{
		super(parentController);
		
		this.Location = Location;
		this.Direction = Direction;
		
		this.isInteractive = isInteractive;
		this.IsPressed = false;
		
		this.PressedColor = PressedColor;
		this.ReleasedColor = ReleasedColor;
		
		this.pressMinimunTime = pressMinimunTime;
		this.MomentTimeStamp = 0;
		
		this.Texture = Texture;
		
		lastTouchPointAtNormalAxisAlign = new vector2d();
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
	
	public vector2d isPointIncontrollerRange(vector2d Ct)
	{
		return null;
	}
	
	
	public synchronized vector2d touchInput(MotionEvent e, vector2d touchPointAtNormalAxisAlign) {
		
		lastTouchPointAtNormalAxisAlign = touchPointAtNormalAxisAlign;
		
		vector2d isPointInControllerRange = isPointIncontrollerRange(touchPointAtNormalAxisAlign);
		
		
		if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
		{
			if (isPointInControllerRange != null)
			{
				if (!IsPressed)
				{
					fireEvent_PressButton();
					PressButton();
				}
				else
				{
					fireEvent_PressingButton();
				}
			}
			else
			{
				ReleaseButton();
			}
		}
		else if (e.getAction() == MotionEvent.ACTION_UP)
		{
			if (isPointInControllerRange != null)
			{
				if (IsPressed)
				{
					fireEvent_ReleaseButton();
					ReleaseButton();
				}
			}
			else
			{
				ReleaseButton();
			}
		}
		
		return isPointInControllerRange;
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

	
	

	
	
	//PressButton
	private Vector<EventListener> _listenersPressButton = new Vector<EventListener>();
	public synchronized void addEventListenerPressButton(IEventListenerPressButton listener)  { _listenersPressButton.add(listener); }
	public synchronized void removeEventListenerPressButton(IEventListenerPressButton listener)   { _listenersPressButton.remove(listener); }

	// call this method whenever you want to notify
	//the event listeners of the particular event
	protected synchronized void fireEvent_PressButton() {
		EventClassGameController e = new EventClassGameController(this, this);
		
		for (EventListener listener : _listenersPressButton) {
			((IEventListenerPressButton)listener).handlePressButton(e);
		}
		
	}
	
	
	
	//PressingButton
	private Vector<EventListener> _listenersPressingButton = new Vector<EventListener>();
	public synchronized void addEventListenerPressingButton(IEventListenerPressingButton listener)  { _listenersPressingButton.add(listener); }
	public synchronized void removeEventListenerPressingButton(IEventListenerPressingButton listener)   { _listenersPressingButton.remove(listener); }

	// call this method whenever you want to notify
	//the event listeners of the particular event
	protected synchronized void fireEvent_PressingButton() {
		EventClassGameController e = new EventClassGameController(this, this);
		
		for (EventListener listener : _listenersPressingButton) {
			((IEventListenerPressingButton)listener).handlePressingButton(e);
		}
		
	}
	
	//ReleaseButton
	private Vector<EventListener> _listenersReleaseButton = new Vector<EventListener>();
	public synchronized void addEventListenerReleaseButton(IEventListenerReleaseButton listener)  { _listenersReleaseButton.add(listener); }
	public synchronized void removeEventListenerReleaseButton(IEventListenerReleaseButton listener)   { _listenersReleaseButton.remove(listener); }

	// call this method whenever you want to notify
	//the event listeners of the particular event
	protected synchronized void fireEvent_ReleaseButton() {
		EventClassGameController e = new EventClassGameController(this, this);
		
		for (EventListener listener : _listenersReleaseButton) {
			((IEventListenerReleaseButton)listener).handleReleaseButton(e);
		}
		
	}
	
	
	

	
}
