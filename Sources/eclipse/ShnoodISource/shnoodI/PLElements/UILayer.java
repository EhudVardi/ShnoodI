package shnoodI.PLElements;


import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Interfaces.IDrawMyself;

public class UILayer extends UIElementNode{

	
	public UILayer(UIElementNode parent, vector2d Location, float Direction) {
		super(parent, Location, Direction);
	}
	
	public void addElementToLayer(UIElementNode element) {
		AddChildElement(element);
	}
	
	public void addAllElementsToLayer(Vector<UIElementNode> elements) {
		for (UIElementNode element : elements) {
			AddChildElement(element);
		}
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		for (IDrawMyself element : children) {
			element.draw(gl, GLESHandler);
		}
	}
	
}


