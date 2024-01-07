package shnoodI.ShndI;

import java.util.Random;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;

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

		//resetAllButtons();
		
		if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
		{
			resetAllButtons();
			if (!mGLSurfaceView.mRenderer.game.IsGameDynamic())
			{
				if (vector2dStatic.Length(vector2dStatic.Sub(mGLSurfaceView.mRenderer.game.pick, mGLSurfaceView.mRenderer.game.release)) == 0)
				{
					mGLSurfaceView.mRenderer.game.release.X = 0.0f;
					mGLSurfaceView.mRenderer.game.release.Y = -100.0f;
				}

				//double rotateAngleSlow = Math.PI / 16000;
				double rotateAngleMedium = Math.PI / 1800;
				double rotateAngleFast = Math.PI / 120;


				Boolean ditTobuttonRotateStrongLeft = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonRotateStrongLeft.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonRotateStrongLeft.Location.Y)) < mGLSurfaceView.mRenderer.buttonRotateStrongLeft.Radious ? true : false;
				Boolean ditTobuttonRotateMediumLeft = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonRotateMediumLeft.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonRotateMediumLeft.Location.Y)) < mGLSurfaceView.mRenderer.buttonRotateMediumLeft.Radious ? true : false;;
				Boolean ditTobuttonRotateMediumRight = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonRotateMediumRight.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonRotateMediumRight.Location.Y)) < mGLSurfaceView.mRenderer.buttonRotateMediumRight.Radious ? true : false;;
				Boolean ditTobuttonRotateStrongRight = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonRotateStrongRight.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonRotateStrongRight.Location.Y)) < mGLSurfaceView.mRenderer.buttonRotateStrongRight.Radious ? true : false;;
				Boolean ditTobuttonFireCue = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonFireCue.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonFireCue.Location.Y)) < mGLSurfaceView.mRenderer.game.pots.get(4).Radious ? true : false;;


				//			Boolean ditToPot1 = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.game.pots.get(0).Location.X, e.getY() - mGLSurfaceView.mRenderer.game.pots.get(0).Location.Y)) < mGLSurfaceView.mRenderer.game.pots.get(0).Radious ? true : false;
				//			Boolean ditToPot2 = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.game.pots.get(1).Location.X, e.getY() - mGLSurfaceView.mRenderer.game.pots.get(1).Location.Y)) < mGLSurfaceView.mRenderer.game.pots.get(1).Radious ? true : false;;
				//			Boolean ditToPot3 = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.game.pots.get(2).Location.X, e.getY() - mGLSurfaceView.mRenderer.game.pots.get(2).Location.Y)) < mGLSurfaceView.mRenderer.game.pots.get(2).Radious ? true : false;;
				//			Boolean ditToPot4 = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.game.pots.get(3).Location.X, e.getY() - mGLSurfaceView.mRenderer.game.pots.get(3).Location.Y)) < mGLSurfaceView.mRenderer.game.pots.get(3).Radious ? true : false;;
				//			Boolean ditToPot5 = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.game.pots.get(4).Location.X, e.getY() - mGLSurfaceView.mRenderer.game.pots.get(4).Location.Y)) < mGLSurfaceView.mRenderer.game.pots.get(4).Radious ? true : false;;
				//			Boolean ditToPot6 = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.game.pots.get(5).Location.X, e.getY() - mGLSurfaceView.mRenderer.game.pots.get(5).Location.Y)) < mGLSurfaceView.mRenderer.game.pots.get(5).Radious ? true : false;;

				if (ditTobuttonRotateStrongLeft)
				{
					//resetAllButtons();
					mGLSurfaceView.mRenderer.buttonRotateStrongLeft.PressButton();
					
					//mGLSurfaceView.mRenderer.game.rotatePickReleaseLeft(rotateAngleFast);
				}
				else if (ditTobuttonRotateMediumLeft)
				{
					//resetAllButtons();
					mGLSurfaceView.mRenderer.buttonRotateMediumLeft.PressButton();
					
					//mGLSurfaceView.mRenderer.game.rotatePickReleaseLeft(rotateAngleMedium);
				}
				else if (ditTobuttonRotateMediumRight)
				{
					//resetAllButtons();
					mGLSurfaceView.mRenderer.buttonRotateMediumRight.PressButton();
					
					//mGLSurfaceView.mRenderer.game.rotatePickReleaseRight(rotateAngleMedium);
				}
				else if (ditTobuttonRotateStrongRight)
				{
					//resetAllButtons();
					mGLSurfaceView.mRenderer.buttonRotateStrongRight.PressButton();
					//mGLSurfaceView.mRenderer.game.rotatePickReleaseRight(rotateAngleFast);
				}
				else if (ditTobuttonFireCue)
				{
					//resetAllButtons();
					mGLSurfaceView.mRenderer.buttonFireCue.PressButton();
					//mGLSurfaceView.mRenderer.game.FireCue();
				}
			}
		}
		else if (e.getAction() == MotionEvent.ACTION_UP)
		{
			resetAllButtons();

//			mGLSurfaceView.mRenderer.game.pick.X = mGLSurfaceView.mRenderer.game.bd.get(0).Location.X;
//			mGLSurfaceView.mRenderer.game.pick.Y = mGLSurfaceView.mRenderer.game.bd.get(0).Location.Y;
//			mGLSurfaceView.mRenderer.game.release.X = e.getX();
//			mGLSurfaceView.mRenderer.game.release.Y = e.getY();
//
//			vector2d pickRelease = vector2dStatic.Sub(mGLSurfaceView.mRenderer.game.release, mGLSurfaceView.mRenderer.game.pick);
//			pickRelease.Normal().Scale(100.0f);
//
//			mGLSurfaceView.mRenderer.game.release = vector2dStatic.Add(mGLSurfaceView.mRenderer.game.pick,pickRelease );

		}

		//
		//				//pick-move-release touch selector
		//				//vector2d touchLocation = new vector2d(-e.getX(), e.getY());
		//				switch (e.getAction()) {
		//
		//				case MotionEvent.ACTION_DOWN:
		//					//mGLSurfaceView.game.pick = new vector2d(e.getX(), e.getY());
		//					//mGLSurfaceView.game.release = new vector2d(e.getX(), e.getY());
		//
		//					mGLSurfaceView.mRenderer.game.pick.X = e.getX();
		//					mGLSurfaceView.mRenderer.game.pick.Y = e.getY();
		//					mGLSurfaceView.mRenderer.game.release.X = e.getX();
		//					mGLSurfaceView.mRenderer.game.release.Y = e.getY();
		//
		//					break;
		//
		//				case MotionEvent.ACTION_MOVE:
		//					//mGLSurfaceView.game.release = new vector2d(e.getX(), e.getY());
		//
		//					mGLSurfaceView.mRenderer.game.pick.X = e.getX();
		//					mGLSurfaceView.mRenderer.game.pick.Y = e.getY();
		//					break;
		//
		//				case MotionEvent.ACTION_UP:
		//					//mGLSurfaceView.mRenderer.game.release = new vector2d(e.getX(), e.getY());
		//					mGLSurfaceView.mRenderer.game.pick.X = e.getX();
		//					mGLSurfaceView.mRenderer.game.pick.Y = e.getY();
		//
		//					//mGLSurfaceView.mRenderer.game.FireCue();
		//					break;
		//				}

		return true;
	}

	private void resetAllButtons() {
		mGLSurfaceView.mRenderer.buttonRotateStrongLeft.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonRotateMediumLeft.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonRotateMediumRight.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonRotateStrongRight.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonFireCue.ReleaseButton();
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


