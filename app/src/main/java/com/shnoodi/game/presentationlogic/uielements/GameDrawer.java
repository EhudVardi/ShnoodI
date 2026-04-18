package com.shnoodi.game.presentationlogic.uielements;

import java.util.EventListener;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.events.EventClassDraw;
import com.shnoodi.game.common.events.IEventListenerDraw;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;

public class GameDrawer extends UILayer{

	public GameDrawer(UILayer parentController, Vector2d Location, float Direction)
	{
		super(parentController, Location, Direction);
	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler)  { fireEvent_Draw(gl); }

	// Draw
	private Vector<EventListener> _listenersDraw = new Vector<EventListener>();
	public synchronized void addEventListenerDraw(IEventListenerDraw listener) {
		_listenersDraw.add(listener);
	}
	public synchronized void removeEventListenerDraw(IEventListenerDraw listener) {
		_listenersDraw.remove(listener);
	}
	protected synchronized void fireEvent_Draw(GL10 gl) {
		EventClassDraw e = new EventClassDraw(this, gl);
		for (EventListener listener : _listenersDraw) {
			((IEventListenerDraw) listener).handleDraw(e, gl);
		}
	}
	

}
