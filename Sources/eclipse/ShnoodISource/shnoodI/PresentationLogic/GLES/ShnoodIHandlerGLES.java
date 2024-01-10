package shnoodI.PresentationLogic.GLES;

import java.io.IOException;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.Vector2d;
import shnoodI.Presentation.R;
import android.content.Context;
import android.graphics.Color;
import android.opengl.GLES20;
import android.opengl.GLU;
import android.opengl.Matrix;

public class ShnoodIHandlerGLES {

	//background color
	public int backgroundColor = Color.rgb(5, 5, 5);


	//drawables

	////special
	public TexFont font;
	////shapes
	public Quad quad;


	//textures
	public Texture texIDCirclePlane;
	public Texture texIDHollowThickerBallPlane;
	//public Texture texIDHollowEvenThickerBallPlane;
	public Texture texIDQuadPlane;
	public Texture texIDButtonArrowPlane;
	public Texture texIDILoveYouShani;
	public Texture texIDGameLayout;


	public ShnoodIHandlerGLES(GL10 gl, Context context) 
	{
		initGLESSettings(gl);
		initTextures(gl, context);
		initTexFont(gl, context);
		initDrawableShapes();
	}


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
	public void initTextures(GL10 gl, Context context) {

		// Loading textures
		texIDCirclePlane = TextureLoader.loadTexture(gl, context, R.drawable.texture_circle_white_300x300);
		texIDHollowThickerBallPlane = TextureLoader.loadTexture(gl, context, R.drawable.texture_thick_hollow_circle_white_300x300);
		//texIDHollowEvenThickerBallPlane = TextureLoader.loadTexture(gl, context, R.drawable.ball_hollow_white_highres_x10_even_thicker_ring);
		texIDQuadPlane = TextureLoader.loadTexture(gl, context, R.drawable.background_white);
		texIDButtonArrowPlane = TextureLoader.loadTexture(gl, context, R.drawable.button_arrow);
		texIDILoveYouShani = TextureLoader.loadTexture(gl, context, R.drawable.i_love_u_shani_flip_h);
		texIDGameLayout = TextureLoader.loadTexture(gl, context, R.drawable.game_background_table_image_800x480_wood_table_shnoodi);
		//TextureLoader.loadTexture(gl, context, R.drawable.game_background_table_image_800x480_green_with_background);
		//TextureLoader.loadTexture(gl, context, R.drawable.game_background_table_image_with_background_800x480);
		//TextureLoader.loadTexture(gl, context, R.drawable.game_background_table_image_800x480_with_object_marks);
	}
	public void initGLESSettings(GL10 gl) {
		gl.glDisable(GL10.GL_DITHER);
		gl.glHint(GL10.GL_PERSPECTIVE_CORRECTION_HINT, GL10.GL_FASTEST);
		gl.glClearColor(.0f, .0f, .0f, 1);
		gl.glShadeModel(GL10.GL_SMOOTH);
		gl.glDisable(GL10.GL_DEPTH_TEST);
		gl.glEnable(GL10.GL_TEXTURE_2D);

		//gl.glDisable(GL10.GL_CULL_FACE);
		gl.glEnable(GL10.GL_CULL_FACE);
		
		gl.glFrontFace(GL10.GL_CW);
		gl.glCullFace(GL10.GL_CCW);

	}    
	public void initDrawableShapes() {
		quad = new Quad();
	}



	public void setViewOrthagonal(GL10 gl, int width, int height) {
		gl.glViewport(0, 0, width, height);

		// Select and reset the projection matrix
		gl.glMatrixMode(GL10.GL_PROJECTION);
		gl.glLoadIdentity();

		// We're using an ortho view for now
		gl.glOrthof(0.0f, (float)width, 0.0f, (float)height, -1.0f, 100.0f); //normal axis
		//gl.glOrthof(0.0f, (float)width, (float)height, 0.0f, -1.0f, 100.0f); //reversed y axis
		//gl.glOrthof(-1, 1, -1 / ratio, 1 / ratio, 0.01f, 100.0f);

		// Select and reset the modelview matrix
		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glLoadIdentity();

	}

	public void setViewPerspective(GL10 gl, int width, int height) {
		gl.glMatrixMode(GL10.GL_PROJECTION);
		float size = .01f * (float) Math.tan(Math.toRadians(45.0) / 2); 
		float ratio = width / height;

		// perspective:
		gl.glFrustumf(-size, size, -size / ratio, size / ratio, 100f, -1f);

		gl.glViewport(0, 0, (int) width, (int) height);
		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glEnable(GL10.GL_DEPTH_TEST);

	}


	/* Sets the projection to the ortho matrix */
	public void gluOrtho2D(GL10 gl, int width, int height){
		GLU.gluOrtho2D( gl, 0, width, 0, height );
	}


	/* Sets the projection to the perspective matrix */
	public void gluPerspective(GL10 gl, int width, int height, float near, float far){
		GLU.gluPerspective( gl, 67, width / height, near, far );
	}

	/* Sets the projection to the model view matrix */
	public void gluLookAt(GL10 gl, 
			float positionX, float positionY, float positionZ,
			float zentrumX, float zentrumY, float zentrumZ,
			float upX, float upY, float upZ ){

		gl.glMatrixMode( GL10.GL_MODELVIEW );
		gl.glLoadIdentity();
		GLU.gluLookAt( gl,positionX, positionY, positionZ, zentrumX, zentrumY, zentrumZ, upX, upY, upZ );
	}




	public int getFontTextWidth(String text) {
		return font.GetTextLength(text);
	}

	public int getFontTextHeight() {
		return font.GetTextHeight();
	}



	public void frameInit(GL10 gl) {
		gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
		gl.glClearColor((float)Color.red(backgroundColor) / 255.0f, 
				(float)Color.green(backgroundColor) / 255.0f, 
				(float)Color.blue(backgroundColor) / 255.0f,
				0.7f);

		gl.glMatrixMode(GL10.GL_MODELVIEW);
		gl.glLoadIdentity();
	}



	public void drawGLESText(GL10 gl, int x, int y, String text, float scale, int color) {

		font.SetScale(scale);
		font.SetCursor(x,y);
		font.SetPolyColor((float)Color.red(color) / 255.0f, 
				(float)Color.green(color) / 255.0f, 
				(float)Color.blue(color) / 255.0f);
		font.Print(gl, text);
		font.SetScale(1.0f);
	}

	public void drawGLESQuad(GL10 gl, float x, float y, float width, float height, float angle, int color, Texture texture) {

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


	public void drawGLESLine_UsingQuadTex(GL10 gl, Vector2d p1, Vector2d p2, float width, int color) {


		float x = (float) ((p1.X + p2.X) /  2f);
		float y = (float) ((p1.Y + p2.Y) /  2f);
		float angle = (float)Math.atan2(p1.Y - p2.Y, p1.X - p2.X); //note: Math.atan2() produces angle in degrees!  i expected it to be in radians;
		float lineLength = (float)Math.sqrt(Math.pow(p1.X - p2.X, 2) + Math.pow(p1.Y - p2.Y, 2));

		drawGLESQuad(gl, x, y, lineLength, width, angle, color, texIDQuadPlane);
	}

	public void drawGLESCircle_UsingQuadTex(GL10 gl, Vector2d loc, float r, int color, Texture texture) {

		drawGLESQuad(gl, (float)loc.X, (float)loc.Y, r * 2f, r * 2f, 0f, color, texture);
	}


	public void drawGLESArrowUsingLine(GL10 gl, Vector2d p1, Vector2d p2, float width, int color, float tipSize, Boolean ratioToLength, double arrowTipOpenAngle) {
		drawGLESLine_UsingQuadTex(gl, p1, p2, width, color);//draw main line
		if (ratioToLength)
		{
			Vector2d tipTemplate = Vector2d.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
			drawGLESLine_UsingQuadTex(gl, p2, Vector2d.Add(p2, Vector2d.RotateLeft(tipTemplate, arrowTipOpenAngle)), width, color);//draw left tip
			drawGLESLine_UsingQuadTex(gl, p2, Vector2d.Add(p2, Vector2d.RotateRight(tipTemplate, arrowTipOpenAngle)), width, color);//draw right tip
		}
		else
		{
			Vector2d tipTemplate = Vector2d.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
			drawGLESLine_UsingQuadTex(gl,p2, Vector2d.Add(p2, Vector2d.RotateLeft(tipTemplate, arrowTipOpenAngle)), width, color);//draw left tip
			drawGLESLine_UsingQuadTex(gl, p2, Vector2d.Add(p2, Vector2d.RotateRight(tipTemplate, arrowTipOpenAngle)), width, color);//draw right tip
		}
	}



}