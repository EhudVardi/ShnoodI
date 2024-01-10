package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.Vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;

public class GameControllerButton extends GameController {

	public GameControllerButton(GameController parentController,
			Texture Texture, Vector2d Location, float Direction,
			Boolean isInteractive, int PressedColor, int ReleasedColor,
			long pressMinimunTimeInSeconds) {
		super(
				parentController,
				Texture,
				Location,
				Direction,
				isInteractive,
				PressedColor,
				ReleasedColor,
				(long) ((double) pressMinimunTimeInSeconds / shnoodI.Common.Constants.Values.NANO_EPSILON));
	}

	protected Vector2d isPointIncontrollerRange(Vector2d Ct) {
		return null;
	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		// draw nothing
	}

}
