package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Events.IDrawMyself;
import shnoodI.Common.Geometry.Vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;




public class UIElementNode implements IDrawMyself{

	public Vector2d Location;
	public float Direction;
	
	
	public UIElementNode(Vector2d Location, float Direction)
	{
		this.Location = Location;
		this.Direction = Direction;
		
	}
	

	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		
	}
	
	
	
	
}


