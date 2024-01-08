package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Events.IDrawMyself;
import shnoodI.Common.Geometry.vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;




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


