package shnoodI.Common.Events;

import java.util.EventListener;
import java.util.EventObject;

public interface IEventListenerPressButton extends EventListener {
	public void handlePressButton(EventObject e);
}
