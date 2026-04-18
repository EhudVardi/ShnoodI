package com.shnoodi.game.presentationlogic.uielements;

import java.util.EventListener;
import java.util.Vector;

import com.shnoodi.game.common.events.EventClassGameController;
import com.shnoodi.game.common.events.IEventListenerPressButton;
import com.shnoodi.game.common.events.IEventListenerPressingButton;
import com.shnoodi.game.common.events.IEventListenerReleaseButton;
import com.shnoodi.game.common.events.ITouchInput;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.presentationlogic.gles.Texture;
import android.view.MotionEvent;

public class GameController extends UILayer implements ITouchInput {

	private Boolean isInteractive;
	private Boolean IsPressed;
	protected int PressedColor;
	protected int ReleasedColor;
	private long pressMinimunTime;
	private long MomentTimeStamp;
	protected Texture Texture;

	public GameController(GameController parentController, Texture Texture,
			Vector2d Location, float Direction, Boolean isInteractive,
			int PressedColor, int ReleasedColor, long pressMinimunTime) {
		super(parentController, Location, Direction);

		this.isInteractive = isInteractive;
		this.IsPressed = false;
		this.PressedColor = PressedColor;
		this.ReleasedColor = ReleasedColor;
		this.pressMinimunTime = pressMinimunTime;
		this.MomentTimeStamp = 0;
		this.Texture = Texture;
	}

	public void PressButton() {
		IsPressed = true;
		this.MomentTimeStamp = System.nanoTime();
	}
	public void ReleaseButton() {
		IsPressed = false;
	}

	protected Boolean isButtonPressTimeOverMinimum() {
		// if pressed the button for "pressMinimunTime" nano seconds
		return (System.nanoTime() - this.MomentTimeStamp > this.pressMinimunTime);
	}

	public int getCurrentButtonColor() {
		return IsPressed ? PressedColor : ReleasedColor;
	}
	
	public Boolean IsPressed(){
		return this.IsPressed;
	}
	
	protected Vector2d isPointIncontrollerRange(Vector2d Ct) {
		return null;
	}
	
	public synchronized Vector2d touchInput(MotionEvent e, Vector2d surfaceSize) {

		Vector2d isPointInControllerRange = isPointIncontrollerRange(new Vector2d(e.getX(), surfaceSize.Y - e.getY()));

		if (isPointInControllerRange != null) {
			if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE) {
				if (!IsPressed) {
					fireEvent_PressButton();
					PressButton();
				} else {
					fireEvent_PressingButton();
				}
			} else if (e.getAction() == MotionEvent.ACTION_UP) {
				if (IsPressed) {
					fireEvent_ReleaseButton();
					ReleaseButton();
				}
			}
		} else {
			ReleaseButton();
		}

		return isPointInControllerRange;
	}

	// PressButton
	private Vector<EventListener> _listenersPressButton = new Vector<EventListener>();
	public synchronized void addEventListenerPressButton(IEventListenerPressButton listener) {
		_listenersPressButton.add(listener);
	}
	public synchronized void removeEventListenerPressButton(IEventListenerPressButton listener) {
		_listenersPressButton.remove(listener);
	}
	protected synchronized void fireEvent_PressButton() {
		EventClassGameController e = new EventClassGameController(this, this);
		for (EventListener listener : _listenersPressButton) {
			((IEventListenerPressButton) listener).handlePressButton(e);
		}
	}

	// PressingButton
	private Vector<EventListener> _listenersPressingButton = new Vector<EventListener>();
	public synchronized void addEventListenerPressingButton(IEventListenerPressingButton listener) {
		_listenersPressingButton.add(listener);
	}
	public synchronized void removeEventListenerPressingButton(IEventListenerPressingButton listener) {
		_listenersPressingButton.remove(listener);
	}
	protected synchronized void fireEvent_PressingButton() {
		EventClassGameController e = new EventClassGameController(this, this);
		for (EventListener listener : _listenersPressingButton) {
			((IEventListenerPressingButton) listener).handlePressingButton(e);
		}
	}

	// ReleaseButton
	private Vector<EventListener> _listenersReleaseButton = new Vector<EventListener>();
	public synchronized void addEventListenerReleaseButton(IEventListenerReleaseButton listener) {
		_listenersReleaseButton.add(listener);
	}
	public synchronized void removeEventListenerReleaseButton(IEventListenerReleaseButton listener) {
		_listenersReleaseButton.remove(listener);
	}
	protected synchronized void fireEvent_ReleaseButton() {
		EventClassGameController e = new EventClassGameController(this, this);
		for (EventListener listener : _listenersReleaseButton) {
			((IEventListenerReleaseButton) listener).handleReleaseButton(e);
		}
	}
}
