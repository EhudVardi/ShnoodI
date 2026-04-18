package com.shnoodi.game.common.events;

public class EventClassPlaySound extends java.util.EventObject {

	private static final long serialVersionUID = 375611550954384933L;

	public int soundID;
	public float volume;

	// here's the constructor
	public EventClassPlaySound(Object source, int soundID, float volume) {
		super(source);
		this.soundID = soundID;
		this.volume = volume;
	}
}