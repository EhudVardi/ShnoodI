package com.shnoodi.game.presentationlogic.uielements;

import com.shnoodi.game.common.events.EventBus;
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
	private final EventBus<IEventListenerPressButton, EventClassGameController> pressButtonBus = new EventBus<>();
	public synchronized void addEventListenerPressButton(IEventListenerPressButton listener) {
		pressButtonBus.subscribe(listener);
	}
	public synchronized void removeEventListenerPressButton(IEventListenerPressButton listener) {
		pressButtonBus.unsubscribe(listener);
	}
	protected synchronized void fireEvent_PressButton() {
		pressButtonBus.publish(new EventClassGameController(this, this),
				IEventListenerPressButton::handlePressButton);
	}

	// PressingButton
	private final EventBus<IEventListenerPressingButton, EventClassGameController> pressingButtonBus = new EventBus<>();
	public synchronized void addEventListenerPressingButton(IEventListenerPressingButton listener) {
		pressingButtonBus.subscribe(listener);
	}
	public synchronized void removeEventListenerPressingButton(IEventListenerPressingButton listener) {
		pressingButtonBus.unsubscribe(listener);
	}
	protected synchronized void fireEvent_PressingButton() {
		pressingButtonBus.publish(new EventClassGameController(this, this),
				IEventListenerPressingButton::handlePressingButton);
	}

	// ReleaseButton
	private final EventBus<IEventListenerReleaseButton, EventClassGameController> releaseButtonBus = new EventBus<>();
	public synchronized void addEventListenerReleaseButton(IEventListenerReleaseButton listener) {
		releaseButtonBus.subscribe(listener);
	}
	public synchronized void removeEventListenerReleaseButton(IEventListenerReleaseButton listener) {
		releaseButtonBus.unsubscribe(listener);
	}
	protected synchronized void fireEvent_ReleaseButton() {
		releaseButtonBus.publish(new EventClassGameController(this, this),
				IEventListenerReleaseButton::handleReleaseButton);
	}

	// Test helpers — invoke event directly without MotionEvent
	void simulatePress() {
		PressButton();
		fireEvent_PressButton();
	}

	void simulateRelease() {
		ReleaseButton();
		fireEvent_ReleaseButton();
	}
}
