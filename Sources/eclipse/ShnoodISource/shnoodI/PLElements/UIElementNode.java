package shnoodI.PLElements;

import java.util.Iterator;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Interfaces.EventClassElementToTree;
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Interfaces.IEventListenerSetAsActiveElement;




public class UIElementNode implements IDrawMyself{

	public vector2d Location;
	public float Direction;
	
	public UIElementNode parent;
	public Vector<UIElementNode> children;

	public UIElementNode(UIElementNode parent, vector2d Location, float Direction)
	{
		this.Location = Location;
		this.Direction = Direction;
		
		this.parent = parent;
		this.children = new Vector<UIElementNode>();
		
		
	}
	
	
	public void AddChildElement(UIElementNode childElement)
	{
		children.add(childElement);
	}

	
	
	public void SetThisAsActive()
	{
		fireEvent_SetAsActiveElement(this);
	}

	public void SetParentAsActive()
	{
		fireEvent_SetAsActiveElement(parent);
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {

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
	private synchronized void fireEvent_SetAsActiveElement(UIElementNode elementToSet) {
		EventClassElementToTree e = new EventClassElementToTree(this, elementToSet);
		Iterator i = _listeners.iterator();
		while(i.hasNext())  {
			((IEventListenerSetAsActiveElement)i.next()).handleSetElementAsActive(e);
		}
	}
}


