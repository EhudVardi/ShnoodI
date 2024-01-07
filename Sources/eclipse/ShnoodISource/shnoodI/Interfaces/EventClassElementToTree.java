package shnoodI.Interfaces;

import shnoodI.PLElements.UIElementNode;
import shnoodI.PLElements.UILayer;


public class EventClassElementToTree extends java.util.EventObject {

	
	public UILayer element;
	
	//here's the constructor
	public EventClassElementToTree(Object source, UILayer element) {
		super(source);
		this.element = element;
	}
}