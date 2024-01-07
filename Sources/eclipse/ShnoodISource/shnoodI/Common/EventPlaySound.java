package shnoodI.Common;


public class EventPlaySound extends java.util.EventObject {
	
	public int soundID;
	public float volume;
	
	//here's the constructor
	public EventPlaySound(Object source, int soundID, float volume) {
		super(source);
		this.soundID = soundID;
		this.volume = volume;
	}
}