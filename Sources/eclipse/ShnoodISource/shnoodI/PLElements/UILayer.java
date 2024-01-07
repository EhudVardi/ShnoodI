package shnoodI.PLElements;


import java.util.Iterator;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Interfaces.EventClassElementToTree;
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Interfaces.IEventListenerSetAsActiveElement;

public class UILayer extends UIElementNode{

	public UILayer parent;
	public Vector<UILayer> children;

	public UILayer(UILayer parent, vector2d Location, float Direction) {
		super(Location, Direction);
		
		this.parent = parent;
		this.children = new Vector<UILayer>();
		
	}
	
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		
		for (IDrawMyself element : children) {
			element.draw(gl, GLESHandler);
		}
	}
	
	
	public void AddChildElement(UILayer childElement)
	{
		children.add(childElement);
	}

	public void AddAllChildElements(Vector<UILayer> childElements)
	{
		for (UILayer element : childElements) {
			AddChildElement(element);
		}
	}

	

	
	public void SetThisAsActive()
	{
		fireEvent_SetAsActiveElement(this);
	}
	
	private Vector<IEventListenerSetAsActiveElement> _listeners = new Vector<IEventListenerSetAsActiveElement>();
	public synchronized void addEventListener_SetAsActiveElement(IEventListenerSetAsActiveElement listener)  {
		_listeners.add(listener);
	}
	public synchronized void removeEventListener_SetAsActiveElement(IEventListenerSetAsActiveElement listener)   {
		_listeners.remove(listener);
	}

	// call this method whenever you want to notify
	//the event listeners of the particular event
	private synchronized void fireEvent_SetAsActiveElement(UILayer elementToSet) {
		EventClassElementToTree e = new EventClassElementToTree(this, elementToSet);
		Iterator i = _listeners.iterator();
		while(i.hasNext())  {
			((IEventListenerSetAsActiveElement)i.next()).handleSetElementAsActive(e);
		}
	}
}


