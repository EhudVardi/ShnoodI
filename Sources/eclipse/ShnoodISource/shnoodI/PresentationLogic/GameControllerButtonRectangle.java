package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;


public class GameControllerButtonRectangle extends GameControllerButton{

	public vector2d Size;
	
	public vector2d LastCueLocToCtLoc;
	
	public GameControllerButtonRectangle(ShnoodIHandlerGLES GLESHandler, vector2d Location, float Direction, int PressedColor, int ReleasedColor, long pressMinimunTime, 
			float Radious, 
			vector2d Size)
	{
		super(GLESHandler, Location, Direction, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		this.Size = Size;
		LastCueLocToCtLoc = null;
	}
	
	public vector2d isPointIncontrollerRange(vector2d Ct, vector2d cueLocation)
	{	
		vector2d tableButtomLeft = new vector2d(this.Location);
		vector2d tableTopRight = new vector2d(this.Location).Add(this.Size);

		if (GameController.inRectabgleRange(Ct, cueLocation, tableButtomLeft, tableTopRight))
		{
			LastCueLocToCtLoc = vector2d.Sub(Ct, cueLocation.Add(tableButtomLeft));
		}
		else
		{
			LastCueLocToCtLoc = null;
		}
		
		return LastCueLocToCtLoc;
	}
	
	
	public void draw(GL10 gl, Texture texture) { }
}
