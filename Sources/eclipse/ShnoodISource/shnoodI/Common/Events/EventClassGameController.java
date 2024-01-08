package shnoodI.Common.Events;

import shnoodI.PresentationLogic.UIElements.GameController;


public class EventClassGameController extends java.util.EventObject {

	private static final long serialVersionUID = 4245658940659163649L;
	
	public GameController controller;
	
	//here's the constructor
	public EventClassGameController(Object source, GameController controller) {
		super(source);
		this.controller = controller;
	}
}