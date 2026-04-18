package com.shnoodi.game.common.events;

import java.util.EventListener;
import java.util.EventObject;

public interface IEventListenerPressingButton extends EventListener {
	public void handlePressingButton(EventObject e);
}
