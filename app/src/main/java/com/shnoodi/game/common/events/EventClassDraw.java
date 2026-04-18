package com.shnoodi.game.common.events;

import javax.microedition.khronos.opengles.GL10;

public class EventClassDraw extends java.util.EventObject {

	private static final long serialVersionUID = 1L;

	public GL10 gl;

	public EventClassDraw(Object source, GL10 gl) {
		super(source);
		this.gl = gl;
	}
}
