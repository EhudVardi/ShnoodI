package com.shnoodi.game.common.events;

import java.util.EventListener;
import java.util.EventObject;

public interface IEventListenerReleaseButton extends EventListener {
	public void handleReleaseButton(EventObject e);
}
