package shnoodI.Interfaces;

import java.util.EventListener;
import java.util.EventObject;

public interface IEventListenerSetAsActiveElement extends EventListener{
	public void handleSetElementAsActive(EventObject e);
}
