package com.shnoodi.game.presentationlogic.uielements;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.presentationlogic.gles.ShnoodIHandlerGLES;
import com.shnoodi.game.presentationlogic.gles.Texture;
import com.shnoodi.game.common.geometry.Surface2D;

public class GameControllerButtonText extends GameControllerButton {

	public String Text;

	ShnoodIHandlerGLES GLESHandlercontextObject;

	public GameControllerButtonText(GameController parentController,
			Texture Texture, Vector2d Location, float Direction,
			Boolean isInteractive, int PressedColor, int ReleasedColor,
			long pressMinimunTime, String Text, ShnoodIHandlerGLES GLESHandler) {
		super(parentController, Texture, Location, Direction, isInteractive,
				PressedColor, ReleasedColor, pressMinimunTime);

		this.Text = Text;
		this.GLESHandlercontextObject = GLESHandler;
	}

	protected Vector2d isPointIncontrollerRange(Vector2d Ct) {
		Vector2d P1 = new Vector2d(this.Location.X
				- GLESHandlercontextObject.getFontTextWidth(Text) / 2f,
				this.Location.Y);
		Vector2d P2 = new Vector2d(this.Location.X
				+ GLESHandlercontextObject.getFontTextWidth(Text) / 2f,
				this.Location.Y);

		double asd = Surface2D.inSegmentRange(Ct, P1, P2,
				GLESHandlercontextObject.getFontTextHeight() / 2);
		if (asd != -1) {
			return new Vector2d(asd, 0f);
		} else {
			return null;
		}
	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		GLESHandler
				.drawGLESText(gl, (int) (this.Location.X - GLESHandler
						.getFontTextWidth(Text) / 2f),
						(int) (this.Location.Y - GLESHandler
								.getFontTextHeight() / 2f), this.Text, 1.0f,
						this.getCurrentButtonColor());
	}

}
