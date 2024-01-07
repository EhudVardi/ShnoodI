package shnoodI.ShndI;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import android.content.Context;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;

class ShnoodIGLES10SurfaceView extends GLSurfaceView 
{
	public ShnoodIGLES10Renderer mRenderer;
	public Context mContext;

	public ShnoodIGLES10SurfaceView(Context context, AudioManager amr) 
	{
		super(context);
		mContext = context;
		mRenderer = new ShnoodIGLES10Renderer(mContext, amr);

		setRenderer(mRenderer);
		setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
	}

	
	
	public void onSurfaceCreated(GL10 gl, EGLConfig config) 
	{

//		gl.glDisable(GL10.GL_DITHER);
//		gl.glHint(GL10.GL_PERSPECTIVE_CORRECTION_HINT, GL10.GL_FASTEST);
//
//		gl.glClearColor(1,1,1,1);
//		gl.glEnable(GL10.GL_CULL_FACE);
//		gl.glShadeModel(GL10.GL_SMOOTH);
//		gl.glEnable(GL10.GL_DEPTH_TEST);
		
	}

	public void onSurfaceChanged(GL10 gl, int width, int height) 
	{
//		gl.glViewport(0, 0, width, height);
//
//		float ratio = (float) width / height;
//		gl.glMatrixMode(GL10.GL_PROJECTION);
//		gl.glLoadIdentity();
//		gl.glFrustumf(-ratio, ratio, -1, 1, 1, 10);
//
//		this.mRenderer.SurfaceWidth = width;
//		this.mRenderer.SurfaceHeight = height;
	}

}