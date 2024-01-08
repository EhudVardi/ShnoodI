package shnoodI.Common.Events;


public class EventClassPlaySound extends java.util.EventObject {
	
	public int soundID;
	public float volume;
	
	//here's the constructor
	public EventClassPlaySound(Object source, int soundID, float volume) {
		super(source);
		this.soundID = soundID;
		this.volume = volume;
	}
}