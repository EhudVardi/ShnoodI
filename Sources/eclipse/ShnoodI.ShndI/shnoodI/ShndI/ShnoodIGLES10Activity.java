package shnoodI.ShndI;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;

import android.app.Activity;
import android.content.Context;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.Window;
import android.view.WindowManager;

public class ShnoodIGLES10Activity extends Activity 
{

	private ShnoodIGLES10SurfaceView mGLSurfaceView;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		SetFullScreen();

		mGLSurfaceView = new ShnoodIGLES10SurfaceView(this);
		setContentView(mGLSurfaceView);
		mGLSurfaceView.requestFocus();
		mGLSurfaceView.setFocusableInTouchMode(true);
	}

	@Override
	protected void onResume() {
		super.onResume();
		mGLSurfaceView.onResume();
	}

	@Override
	protected void onPause() {
		super.onPause();
		mGLSurfaceView.onPause();
	}



	@Override public boolean onTrackballEvent(MotionEvent e) {
		//
		return true;
	}

	@Override public boolean onTouchEvent(MotionEvent e) {

		//pick-move-release touch selector
		
		//vector2d touchLocation = new vector2d(-e.getX(), e.getY());
		switch (e.getAction()) {

		case MotionEvent.ACTION_DOWN:
			//mGLSurfaceView.game.pick = new vector2d(-e.getX(), e.getY());
			//mGLSurfaceView.game.release = new vector2d(-e.getX(), e.getY());
			
//			mGLSurfaceView.mRenderer.game.pick.X = -e.getX();
//			mGLSurfaceView.mRenderer.game.pick.Y = -e.getY();
//			mGLSurfaceView.mRenderer.game.release.X = -e.getX();
//			mGLSurfaceView.mRenderer.game.release.Y = -e.getY();
			
			mGLSurfaceView.mRenderer.game.pick.X = e.getX();
			mGLSurfaceView.mRenderer.game.pick.Y = e.getY();
			mGLSurfaceView.mRenderer.game.release.X = e.getX();
			mGLSurfaceView.mRenderer.game.release.Y = e.getY();
			
			break;

		case MotionEvent.ACTION_MOVE:
			//mGLSurfaceView.game.release = new vector2d(-e.getX(), e.getY());
			
			//mGLSurfaceView.mRenderer.game.release.X = -e.getX();
			//mGLSurfaceView.mRenderer.game.release.Y = -e.getY();
			mGLSurfaceView.mRenderer.game.pick.X = e.getX();
			mGLSurfaceView.mRenderer.game.pick.Y = e.getY();
			break;

		case MotionEvent.ACTION_UP:
			//mGLSurfaceView.mRenderer.game.release = new vector2d(-e.getX(), e.getY());
			//mGLSurfaceView.mRenderer.game.release.X = -e.getX();
			//mGLSurfaceView.mRenderer.game.release.Y = -e.getY();
			mGLSurfaceView.mRenderer.game.pick.X = e.getX();
			mGLSurfaceView.mRenderer.game.pick.Y = e.getY();
			
			mGLSurfaceView.mRenderer.game.FireCue();
			break;

		}
		return true;
	}
	//
	//}


	private void SetFullScreen() {
		// Set fullscreen
		this.requestWindowFeature(Window.FEATURE_NO_TITLE); // (NEW)
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN); // (NEW)
		//
	}




}

class ShnoodIGLES10SurfaceView extends GLSurfaceView 
{
	public ShnoodIGLES10Renderer mRenderer;
	public Context mContext;

	public ShnoodIGLES10SurfaceView(Context context) 
	{
		super(context);
		mContext = context;
		mRenderer = new ShnoodIGLES10Renderer(mContext);

		setRenderer(mRenderer);
		setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
	}


	public void onSurfaceChanged(GL10 gl, int width, int height) 
	{
		gl.glViewport(0, 0, width, height);

		float ratio = (float) width / height;
		gl.glMatrixMode(GL10.GL_PROJECTION);
		gl.glLoadIdentity();
		gl.glFrustumf(-ratio, ratio, -1, 1, 1, 10);

		this.mRenderer.SurfaceWidth = width;
		this.mRenderer.SurfaceHeight = height;

	}


	public void onSurfaceCreated(GL10 gl, EGLConfig config) 
	{

		gl.glDisable(GL10.GL_DITHER);
		gl.glHint(GL10.GL_PERSPECTIVE_CORRECTION_HINT, GL10.GL_FASTEST);

		gl.glClearColor(1,1,1,1);
		gl.glEnable(GL10.GL_CULL_FACE);
		gl.glShadeModel(GL10.GL_SMOOTH);
		gl.glEnable(GL10.GL_DEPTH_TEST);
	}

}


