package com.shnoodi.game.presentationlogic.uielements;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;
import com.shnoodi.game.presentationlogic.gles.Texture;
import com.shnoodi.game.common.geometry.Surface2D;

public class GameControllerButtonCircle extends GameControllerButton {

	public float Radious;

	public GameControllerButtonCircle(GameController parentController,
			Texture Texture, Vector2d Location, float Direction,
			Boolean isInteractive, int PressedColor, int ReleasedColor,
			long pressMinimunTimeInSeconds, float Radious) {
		super(
				parentController,
				Texture,
				Location,
				Direction,
				isInteractive,
				PressedColor,
				ReleasedColor,
				(long) ((double) pressMinimunTimeInSeconds / com.shnoodi.game.common.constants.Values.NANO_EPSILON));

		this.Radious = Radious;
	}

	protected Vector2d isPointIncontrollerRange(Vector2d Ct) {
		return Surface2D.inCircleRange(Ct, this.Location, this.Radious);
	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		GLESHandler.drawGLESQuad(gl, (float) this.Location.X,
				(float) this.Location.Y, this.Radious * 2, this.Radious * 2,
				this.Direction, this.getCurrentButtonColor(), this.Texture);
	}

}
