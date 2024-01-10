package shnoodI.Common.Events;

import java.util.EventListener;
import java.util.EventObject;

public interface IEventListenerPressingButton extends EventListener {
	public void handlePressingButton(EventObject e);
}
