package com.shnoodi.game.presentationlogic.uielements;

import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.events.EventBus;
import com.shnoodi.game.common.events.EventClassElementToTree;
import com.shnoodi.game.common.events.IDrawMyself;
import com.shnoodi.game.common.events.IEventListenerSetAsActiveElement;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;

public class UILayer extends UIElementNode {

	public UILayer parent;
	public Vector<UILayer> children;

	public UILayer(UILayer parent, Vector2d Location, float Direction) {
		super(Location, Direction);

		this.parent = parent;
		this.children = new Vector<UILayer>();
	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		for (IDrawMyself element : children) {
			element.draw(gl, GLESHandler);
		}
	}

	public void AddChildElement(UILayer childElement) {
		children.add(childElement);
	}

	public void AddAllChildElements(Vector<UILayer> childElements) {
		for (UILayer element : childElements) {
			AddChildElement(element);
		}
	}

	public void SetThisAsActive() {
		fireEvent_SetAsActiveElement(this);
	}

	private final EventBus<IEventListenerSetAsActiveElement, EventClassElementToTree> activeElementBus = new EventBus<>();

	public synchronized void addEventListener_SetAsActiveElement(
			IEventListenerSetAsActiveElement listener) {
		activeElementBus.subscribe(listener);
	}

	public synchronized void removeEventListener_SetAsActiveElement(
			IEventListenerSetAsActiveElement listener) {
		activeElementBus.unsubscribe(listener);
	}

	private synchronized void fireEvent_SetAsActiveElement(UILayer elementToSet) {
		activeElementBus.publish(new EventClassElementToTree(this, elementToSet),
				IEventListenerSetAsActiveElement::handleSetElementAsActive);
	}
}
