package com.shnoodi.game.common.events;

import java.util.EventListener;
import java.util.EventObject;

import javax.microedition.khronos.opengles.GL10;

public interface IEventListenerDraw extends EventListener {
	public void handleDraw(EventObject e, GL10 gl);
}
