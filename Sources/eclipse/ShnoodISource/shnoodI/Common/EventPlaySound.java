package shnoodI.Common;


public class EventPlaySound extends java.util.EventObject {
	
	public int soundID;
	
	//here's the constructor
	public EventPlaySound(Object source, int soundID) {
		super(source);
		this.soundID = soundID;
	}
}