package shnoodI.Interfaces;

import shnoodI.PLElements.UIElementNode;


public class EventClassElementToTree extends java.util.EventObject {

	
	public UIElementNode element;
	
	//here's the constructor
	public EventClassElementToTree(Object source, UIElementNode element) {
		super(source);
		this.element = element;
	}
}