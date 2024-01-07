package shnoodI.ShndI;

import java.util.Random;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Ball;
import shnoodI.Common.ControllerRuler;
import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;

import android.R.bool;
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
					mGLSurfaceView.mRenderer.game.release.Y = -80.0f;
				}

				
				Boolean ditTobuttonRotateStrongLeft = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonRotateStrongLeft.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonRotateStrongLeft.Location.Y)) < mGLSurfaceView.mRenderer.buttonRotateStrongLeft.Radious ? true : false;
				Boolean ditTobuttonRotateMediumLeft = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonRotateMediumLeft.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonRotateMediumLeft.Location.Y)) < mGLSurfaceView.mRenderer.buttonRotateMediumLeft.Radious ? true : false;;
				Boolean ditTobuttonRotateMediumRight = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonRotateMediumRight.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonRotateMediumRight.Location.Y)) < mGLSurfaceView.mRenderer.buttonRotateMediumRight.Radious ? true : false;;
				Boolean ditTobuttonRotateStrongRight = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonRotateStrongRight.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonRotateStrongRight.Location.Y)) < mGLSurfaceView.mRenderer.buttonRotateStrongRight.Radious ? true : false;;
				Boolean ditTobuttonFireCue = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonFireCue.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonFireCue.Location.Y)) < mGLSurfaceView.mRenderer.buttonFireCue.Radious ? true : false;;
				Boolean ditTobuttonShowMenu = vector2dStatic.Length(new vector2d(e.getX() - mGLSurfaceView.mRenderer.buttonShowMenu.Location.X, e.getY() - mGLSurfaceView.mRenderer.buttonShowMenu.Location.Y)) < mGLSurfaceView.mRenderer.buttonShowMenu.Radious ? true : false;;

				//figure out if a point is within a rectangle
				//solution: Boolean inSegmentRangeFunc = inSegmentRange(Ct,P1,P2, ruler.Width); 

				ControllerRuler ruler = mGLSurfaceView.mRenderer.rulerFireStrength;

				vector2d Ct = new vector2d(e.getX(), e.getY());
				vector2d P1 = ruler.Location; 
				vector2d P2 = new vector2d(ruler.Location.X +  ruler.Length * Math.cos(ruler.Direction), ruler.Location.Y +  ruler.Length * Math.sin(ruler.Direction));

				//				vector2d P1Ct = vector2d.Sub(Ct, P1);
				//				vector2d P2Ct = vector2d.Sub(Ct, P2);
				//
				//				vector2d P1P2n = vector2d.Sub(P2, P1).Normal();
				//
				//
				//				double distFromStartPerp = vector2d.Dot(P1P2n, P1Ct);
				//				double distFromEndPerp = vector2d.Dot(P1P2n, P2Ct);
				//				double distFromRulerLine = Math.abs(vector2dStatic.Dot(vector2dStatic.LeftPerp(P1P2n), P2Ct));
				//				Boolean inRulerRange = distFromStartPerp > 0.0 && distFromEndPerp < 0.0  &&  distFromRulerLine < ruler.Width;

				double inRulerRange = inRulerRange(Ct, P1, P2, ruler.Width);

				vector2d tableP1 = new vector2d(mGLSurfaceView.mRenderer.game.maxX / 2f, 0);
				vector2d tableP2 = new vector2d(mGLSurfaceView.mRenderer.game.maxX / 2f, mGLSurfaceView.mRenderer.game.maxY);
				Boolean inGameTableRange = inSegmentRange(Ct,   tableP1, tableP2, mGLSurfaceView.mRenderer.game.maxX /2f);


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
				else if (ditTobuttonShowMenu)
				{
					mGLSurfaceView.mRenderer.OnPressNewGameTime = System.nanoTime();
					mGLSurfaceView.mRenderer.buttonShowMenu.PressButton();
				}
				
				else if (inRulerRange != -1f)
				{
					mGLSurfaceView.mRenderer.rulerFireStrength.Position = (float) (inRulerRange / mGLSurfaceView.mRenderer.rulerFireStrength.Length);
				}
				else if (inGameTableRange)
				{
					vector2d pickRelease = vector2dStatic.Sub(Ct, mGLSurfaceView.mRenderer.game.bd.get(0).Location).Normal().Scale(80f);
					
					mGLSurfaceView.mRenderer.game.pick = new vector2d();
					mGLSurfaceView.mRenderer.game.release = pickRelease;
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
		mGLSurfaceView.mRenderer.buttonShowMenu.ReleaseButton();
	}
	//
	//}


	private void SetFullScreen() {
		// Set fullscreen
		this.requestWindowFeature(Window.FEATURE_NO_TITLE); // (NEW)
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN); // (NEW)
		//
	}


	private Boolean inSegmentRange(vector2d Ct,vector2d P1,vector2d P2, double segmentWidth) {

		vector2d P1Ct = vector2d.Sub(Ct, P1);
		vector2d P2Ct = vector2d.Sub(Ct, P2);

		vector2d P1P2n = vector2d.Sub(P2, P1).Normal();


		double distFromStartPerp = vector2d.Dot(P1P2n, P1Ct);
		double distFromEndPerp = vector2d.Dot(P1P2n, P2Ct);
		double distFromRulerLine = Math.abs(vector2dStatic.Dot(vector2dStatic.LeftPerp(P1P2n), P2Ct));
		Boolean inSegmentRange = distFromStartPerp > 0.0 && distFromEndPerp < 0.0  &&  distFromRulerLine < segmentWidth;

		return inSegmentRange;
	}

	private double inRulerRange(vector2d Ct,vector2d P1,vector2d P2, double segmentWidth) {

		vector2d P1Ct = vector2d.Sub(Ct, P1);
		vector2d P2Ct = vector2d.Sub(Ct, P2);

		vector2d P1P2n = vector2d.Sub(P2, P1).Normal();


		double distFromStartPerp = vector2d.Dot(P1P2n, P1Ct);
		double distFromEndPerp = vector2d.Dot(P1P2n, P2Ct);
		double distFromRulerLine = Math.abs(vector2dStatic.Dot(vector2dStatic.LeftPerp(P1P2n), P2Ct));
		Boolean inSegmentRange = distFromStartPerp > 0.0 && distFromEndPerp < 0.0  &&  distFromRulerLine < segmentWidth;

		if (inSegmentRange)
		{
			return distFromStartPerp;
		}
		else
		{
			return  -1;
		}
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
		
		int width = this.getWidth();
		int height = this.getHeight();
		
		
	}

}


