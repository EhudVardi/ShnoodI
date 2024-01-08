package shnoodI.Common.Events;

import shnoodI.PresentationLogic.UIElements.UILayer;


public class EventClassElementToTree extends java.util.EventObject {

	
	public UILayer element;
	
	//here's the constructor
	public EventClassElementToTree(Object source, UILayer element) {
		super(source);
		this.element = element;
	}
}