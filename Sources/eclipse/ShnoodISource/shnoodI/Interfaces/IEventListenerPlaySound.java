package shnoodI.Interfaces;

import java.util.EventListener;
import java.util.EventObject;

public interface IEventListenerPlaySound extends EventListener{
	public void handlePlaySound(EventObject e);
}