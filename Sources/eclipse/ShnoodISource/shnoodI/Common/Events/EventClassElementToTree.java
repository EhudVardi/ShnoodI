package shnoodI.Common.Events;

import shnoodI.PresentationLogic.UIElements.UILayer;


public class EventClassElementToTree extends java.util.EventObject {

	private static final long serialVersionUID = 3714783073538013949L;
	
	public UILayer element;
	
	//here's the constructor
	public EventClassElementToTree(Object source, UILayer element) {
		super(source);
		this.element = element;
	}
}