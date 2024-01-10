package shnoodI.PresentationLogic.UIElements;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.Vector2d;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;

public class GameDrawerText extends GameDrawer {

	public String Text;
	public float Scale;
	public int Color;

	public GameDrawerText(UILayer parentController, Vector2d Location,
			float Direction, ShnoodIGame game, Vector2d surfaceSize,
			String Text, float Scale, int Color) {
		super(parentController, Location, Direction, game, surfaceSize);
		this.Text = Text;
		this.Scale = Scale;
		this.Color = Color;
	}

	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		GLESHandler.drawGLESText(
				gl,
				(int) this.Location.X
						- GLESHandler.font.GetTextLength(this.Text) / 2,
				(int) this.Location.Y - GLESHandler.font.GetTextHeight() / 2,
				this.Text, this.Scale, this.Color);
	}

}
