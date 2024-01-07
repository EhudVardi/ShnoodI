package shnoodI.PresentationLogic;

import java.io.IOException;
import java.util.HashMap;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.Quad;
import shnoodI.GLES.TexFont;
import shnoodI.GLES.Texture;

import android.content.Context;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.SoundPool;

public class ShnoodIHandlerGLES
{
	public TexFont font;
	public Quad quad;

	public void initTexFont(GL10 gl, Context context) {
		// init font
		font = new TexFont(context,gl);
		// Load font file from Assets
		try
		{
			// Note, this is an 8bit BFF file and will be used as alpha channel only
			font.LoadFont("Arial-alpha.bff",gl);  //"Arial-alpha.bff"  "Brush Script MT Italic.bff"  "Brush Script MT Italic2.bff"  "Colonna MT.bff"
		} 
		catch (IOException e) 
		{
			e.printStackTrace();
		}
	}
	public void initDrawableShapes() {
		this.quad = new Quad();
	}
	
	
	private void drawGLESText(GL10 gl, String text, float scale, int x, int y, int color) {

		font.SetScale(scale);
		font.SetCursor(x,y);
		font.SetPolyColor((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f);
		font.Print(gl, text);
		font.SetScale(1.0f);
	}
	
	private void drawGLESTextureQuad(GL10 gl, float x, float y, float angle, int color, float width, float height, Texture texture) {

		gl.glLoadIdentity();
		gl.glBindTexture(GL10.GL_TEXTURE_2D, texture.texID);

		gl.glTranslatef(x, y, 0.0f);

		gl.glRotatef(angle / (float)Math.PI * 180f,0.0f,0.0f,1.f);

		gl.glScalef(width / quad.getDiameter(), height / quad.getDiameter(), 1.0f);

		gl.glColor4f((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f,
				(float)Color.alpha(color) / 255.0f);

		quad.draw(gl);
	}

	
	private void drawGLESLine_UsingQuadTex(GL10 gl, vector2d p1, vector2d p2, float width, int color) {

		
		float x = (float) ((p1.X + p2.X) /  2f);
		float y = (float) ((p1.Y + p2.Y) /  2f);
		float angle = (float)Math.atan2(p1.Y - p2.Y, p1.X - p2.X); //note: Math.atan2() produces angle in degrees!  i expected it to be in radians;
		float lineLength = (float)Math.sqrt(Math.pow(p1.X - p2.X, 2) + Math.pow(p1.Y - p2.Y, 2));
		
		//drawGLESTextureQuad(gl, x, y, angle, color, lineLength, width, texIDQuadPlane);
	}

	private void drawGLESCircle_UsingQuadTex(GL10 gl, vector2d loc, float r, int color, Texture texture) {
		
		drawGLESTextureQuad(gl, (float)loc.X, (float)loc.Y, 0f, color, r * 2f, r * 2f, texture);
	}

	
	private void drawGLESArrowUsingLine(GL10 gl, vector2d p1, vector2d p2, float tipSize, int color, Boolean ratioToLength, double arrowTipOpenAngle) {
		drawGLESLine_UsingQuadTex(gl, p1, p2, 1f, color);//draw main line
		if (ratioToLength)
		{
			vector2d tipTemplate = vector2d.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
			drawGLESLine_UsingQuadTex(gl, p2, vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, arrowTipOpenAngle)), 1f, color);//draw left tip
			drawGLESLine_UsingQuadTex(gl, p2, vector2d.Add(p2, vector2d.RotateRight(tipTemplate, arrowTipOpenAngle)), 1f, color);//draw right tip
		}
		else
		{
			vector2d tipTemplate = vector2d.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
			drawGLESLine_UsingQuadTex(gl,p2, vector2d.Add(p2, vector2d.RotateLeft(tipTemplate, arrowTipOpenAngle)), 1f, color);//draw left tip
			drawGLESLine_UsingQuadTex(gl, p2, vector2d.Add(p2, vector2d.RotateRight(tipTemplate, arrowTipOpenAngle)), 1f, color);//draw right tip
		}
	}

	
}