package com.shnoodi.game.presentationlogic.uielements;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.events.EventBus;
import com.shnoodi.game.common.events.EventClassDraw;
import com.shnoodi.game.common.events.IEventListenerDraw;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;

public class GameDrawer extends UILayer {

	public GameDrawer(UILayer parentController, Vector2d Location, float Direction) {
		super(parentController, Location, Direction);
	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { fireEvent_Draw(gl); }

	// Draw
	private final EventBus<IEventListenerDraw, EventClassDraw> drawBus = new EventBus<>();
	public synchronized void addEventListenerDraw(IEventListenerDraw listener) {
		drawBus.subscribe(listener);
	}
	public synchronized void removeEventListenerDraw(IEventListenerDraw listener) {
		drawBus.unsubscribe(listener);
	}
	protected synchronized void fireEvent_Draw(GL10 gl) {
		drawBus.publish(new EventClassDraw(this, gl), (l, e) -> l.handleDraw(e, gl));
	}
}
