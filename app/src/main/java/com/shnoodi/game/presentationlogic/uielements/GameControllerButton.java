package com.shnoodi.game.presentationlogic.uielements;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;
import com.shnoodi.game.presentationlogic.gles.Texture;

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
				(long) ((double) pressMinimunTimeInSeconds / com.shnoodi.game.common.constants.Values.NANO_EPSILON));
	}

	protected Vector2d isPointIncontrollerRange(Vector2d Ct) {
		return null;
	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		// draw nothing
	}

}
