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
	
	
	public UIElementNode(vector2d Location, float Direction)
	{
		this.Location = Location;
		this.Direction = Direction;
		
	}
	

	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		
	}
	
	
	
	
}


