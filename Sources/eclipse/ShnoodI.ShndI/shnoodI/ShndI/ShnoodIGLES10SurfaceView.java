package shnoodI.ShndI;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.ControllerButton;
import shnoodI.Common.ControllerRuler;
import shnoodI.Common.GameState;
import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;

import android.content.Context;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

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
	
	@Override 
	public boolean onTrackballEvent(MotionEvent e) {
		return true;
	}

	@Override 
	public boolean onTouchEvent(MotionEvent e) {

		//resetAllButtons();

		if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
		{
			releaseAllUIControls();
			
			vector2d Ct = new vector2d(e.getX(), e.getY());
			
			Boolean ditTobuttonShowMenu = inCircleButtonRange(e.getX(),e.getY(), mRenderer.buttonShowMainMenu);
			
			if (ditTobuttonShowMenu)
			{
				mRenderer.buttonShowMainMenu.MomentTimeStamp = System.nanoTime();
				mRenderer.buttonShowMainMenu.PressButton();
			}
			
			if (mRenderer.game.gameState == GameState.Menu)
			{
				
//				Boolean inMenuButtonOption_StartNewGame_Range = inSegmentRange(Ct, new vector2d(mRenderer.buttonMenuOption_StartNewGame.Location.X, getHeight() - (mRenderer.buttonMenuOption_StartNewGame.Location.Y + mRenderer.font.GetTextHeight() / 2f))  , new vector2d(mRenderer.buttonMenuOption_StartNewGame.Location.X + mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_StartNewGame.Text), getHeight() - (mRenderer.buttonMenuOption_StartNewGame.Location.Y + mRenderer.font.GetTextHeight() / 2f)), (float)mRenderer.font.GetTextHeight() / 2f);
//				Boolean inMenuButtonOption_ResumeGame_Range = inSegmentRange(Ct, new vector2d(mRenderer.buttonMenuOption_ResumeGame.Location.X, getHeight() - (mRenderer.buttonMenuOption_ResumeGame.Location.Y + mRenderer.font.GetTextHeight() / 2f))  , new vector2d(mRenderer.buttonMenuOption_ResumeGame.Location.X + mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_ResumeGame.Text), getHeight() - (mRenderer.buttonMenuOption_ResumeGame.Location.Y + mRenderer.font.GetTextHeight() / 2f)), (float)mRenderer.font.GetTextHeight() / 2f);
//				Boolean inMenuButtonOption_Settings_Range = inSegmentRange(Ct, new vector2d(mRenderer.buttonMenuOption_Settings.Location.X, getHeight() - (mRenderer.buttonMenuOption_Settings.Location.Y + mRenderer.font.GetTextHeight() / 2f))  , new vector2d(mRenderer.buttonMenuOption_Settings.Location.X + mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_Settings.Text), getHeight() - (mRenderer.buttonMenuOption_Settings.Location.Y + mRenderer.font.GetTextHeight() / 2f)), (float)mRenderer.font.GetTextHeight() / 2f);
//				Boolean inMenuButtonOption_Credits_Range = inSegmentRange(Ct, new vector2d(mRenderer.buttonMenuOption_Credits.Location.X, getHeight() - (mRenderer.buttonMenuOption_Credits.Location.Y + mRenderer.font.GetTextHeight() / 2f))  , new vector2d(mRenderer.buttonMenuOption_Credits.Location.X + mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_Credits.Text), getHeight() - (mRenderer.buttonMenuOption_Credits.Location.Y + mRenderer.font.GetTextHeight() / 2f)), (float)mRenderer.font.GetTextHeight() / 2f);
//				Boolean inMenuButtonOption_Exit_Range = inSegmentRange(Ct, new vector2d(mRenderer.buttonMenuOption_Exit.Location.X, getHeight() - (mRenderer.buttonMenuOption_Exit.Location.Y + mRenderer.font.GetTextHeight() / 2f))  , new vector2d(mRenderer.buttonMenuOption_Exit.Location.X + mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_Exit.Text), getHeight() - (mRenderer.buttonMenuOption_Exit.Location.Y + mRenderer.font.GetTextHeight() / 2f)), (float)mRenderer.font.GetTextHeight() / 2f);
				
				Boolean inMenuButtonOption_StartNewGame_Range = inTextButtonRange(Ct, mRenderer.buttonMenuOption_StartNewGame, mRenderer.font.GetTextHeight(), mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_StartNewGame.Text)) ;
				Boolean inMenuButtonOption_ResumeGame_Range = inTextButtonRange(Ct, mRenderer.buttonMenuOption_ResumeGame, mRenderer.font.GetTextHeight(), mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_ResumeGame.Text)) ;
				Boolean inMenuButtonOption_Settings_Range = inTextButtonRange(Ct, mRenderer.buttonMenuOption_Settings, mRenderer.font.GetTextHeight(), mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_Settings.Text)) ;
				Boolean inMenuButtonOption_Credits_Range = inTextButtonRange(Ct, mRenderer.buttonMenuOption_Credits, mRenderer.font.GetTextHeight(), mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_Credits.Text)) ;
				Boolean inMenuButtonOption_Exit_Range = inTextButtonRange(Ct, mRenderer.buttonMenuOption_Exit, mRenderer.font.GetTextHeight(), mRenderer.font.GetTextLength(mRenderer.buttonMenuOption_Exit.Text)) ;
				
				
				if (inMenuButtonOption_StartNewGame_Range)
				{
					mRenderer.buttonMenuOption_StartNewGame.PressButton();
				}
				else if (inMenuButtonOption_ResumeGame_Range)
				{
					mRenderer.buttonMenuOption_ResumeGame.PressButton();
				}
				else if (inMenuButtonOption_Settings_Range)
				{
					mRenderer.buttonMenuOption_Settings.PressButton();
				}
				else if (inMenuButtonOption_Credits_Range)
				{
					mRenderer.buttonMenuOption_Credits.PressButton();
				}
				else if (inMenuButtonOption_Exit_Range)
				{
					mRenderer.buttonMenuOption_Exit.PressButton();
				}
				
			}
			else if (!mRenderer.game.IsGameDynamic())
			{

				if (vector2dStatic.Length(vector2dStatic.Sub(mRenderer.game.pick, mRenderer.game.release)) == 0)
				{
					mRenderer.game.release.X = 0.0f;
					mRenderer.game.release.Y = -80.0f;
				}

				
				Boolean ditTobuttonRotateStrongLeft = inCircleButtonRange(e.getX(),e.getY(), mRenderer.buttonRotateStrongLeft);
				Boolean ditTobuttonRotateMediumLeft = inCircleButtonRange(e.getX(),e.getY(), mRenderer.buttonRotateMediumLeft);
				Boolean ditTobuttonRotateMediumRight = inCircleButtonRange(e.getX(),e.getY(), mRenderer.buttonRotateMediumRight);
				Boolean ditTobuttonRotateStrongRight = inCircleButtonRange(e.getX(),e.getY(), mRenderer.buttonRotateStrongRight);
				Boolean ditTobuttonFireCue = inCircleButtonRange(e.getX(),e.getY(), mRenderer.buttonFireCue);
				
				
				ControllerRuler ruler = mRenderer.rulerFireStrength;

				vector2d P1 = ruler.Location; 
				vector2d P2 = new vector2d(ruler.Location.X +  ruler.Length * Math.cos(ruler.Direction), ruler.Location.Y +  ruler.Length * Math.sin(ruler.Direction));

				double inRulerRange = inRulerRange(Ct, P1, P2, ruler.Width);

				vector2d tableP1 = new vector2d(mRenderer.game.maxX / 2f, 0);
				vector2d tableP2 = new vector2d(mRenderer.game.maxX / 2f, mRenderer.game.maxY);
				Boolean inGameTableRange = inSegmentRange(Ct,  tableP1, tableP2, mRenderer.game.maxX /2f);

				
				
				if (ditTobuttonRotateStrongLeft)
				{
					mRenderer.buttonRotateStrongLeft.PressButton();
				}
				else if (ditTobuttonRotateMediumLeft)
				{
					mRenderer.buttonRotateMediumLeft.PressButton();
				}
				else if (ditTobuttonRotateMediumRight)
				{
					mRenderer.buttonRotateMediumRight.PressButton();
				}
				else if (ditTobuttonRotateStrongRight)
				{
					mRenderer.buttonRotateStrongRight.PressButton();
				}
				else if (ditTobuttonFireCue)
				{
					mRenderer.buttonFireCue.MomentTimeStamp = System.nanoTime();
					mRenderer.buttonFireCue.PressButton();
				}
				
				else if (inRulerRange != -1f)
				{
					mRenderer.rulerFireStrength.Position = (float) (inRulerRange / mRenderer.rulerFireStrength.Length);
				}
				else if (inGameTableRange)
				{
					vector2d pickRelease = vector2dStatic.Sub(Ct, mRenderer.game.bd.get(0).Location).Normal().Scale(80f);
					
					mRenderer.game.pick = new vector2d();
					mRenderer.game.release = pickRelease;
				}
			}
			

			
		}
		else if (e.getAction() == MotionEvent.ACTION_UP)
		{
			releaseAllUIControls();
		}

		return true;
	}

	

	private Boolean inCircleButtonRange(float px,float py, ControllerButton button) {
		return vector2dStatic.Length(new vector2d(px - button.Location.X, py - button.Location.Y)) < button.Radious ? true : false;
	}

	private Boolean inTextButtonRange(vector2d Ct, ControllerButton b, float textNormalScaleHeight, float textNormalScaleLength) {
		
		return inSegmentRange(Ct, new vector2d(b.Location.X, getHeight() - (b.Location.Y + textNormalScaleHeight / 2f * b.Radious))  , new vector2d(b.Location.X + textNormalScaleLength, getHeight() - (b.Location.Y + textNormalScaleHeight / 2f)), textNormalScaleHeight / 2f);
		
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

	
	
	private void releaseAllUIControls() {
		mRenderer.buttonRotateStrongLeft.ReleaseButton();
		mRenderer.buttonRotateMediumLeft.ReleaseButton();
		mRenderer.buttonRotateMediumRight.ReleaseButton();
		mRenderer.buttonRotateStrongRight.ReleaseButton();
		mRenderer.buttonFireCue.ReleaseButton();
		mRenderer.buttonShowMainMenu.ReleaseButton();
		
		mRenderer.buttonMenuOption_StartNewGame.ReleaseButton();
		mRenderer.buttonMenuOption_ResumeGame.ReleaseButton();
		mRenderer.buttonMenuOption_Settings.ReleaseButton();
		mRenderer.buttonMenuOption_Credits.ReleaseButton();
		mRenderer.buttonMenuOption_Exit.ReleaseButton();
	}
	
	
	
	private void oldTouchRespondFunction(MotionEvent e) {
		//pick-move-release touch selector
		//vector2d touchLocation = new vector2d(-e.getX(), e.getY());
		switch (e.getAction()) {

		case MotionEvent.ACTION_DOWN:
			//mGLSurfaceView.game.pick = new vector2d(e.getX(), e.getY());
			//mGLSurfaceView.game.release = new vector2d(e.getX(), e.getY());

			mRenderer.game.pick.X = e.getX();
			mRenderer.game.pick.Y = e.getY();
			mRenderer.game.release.X = e.getX();
			mRenderer.game.release.Y = e.getY();

			break;

		case MotionEvent.ACTION_MOVE:
			//mGLSurfaceView.game.release = new vector2d(e.getX(), e.getY());

			mRenderer.game.pick.X = e.getX();
			mRenderer.game.pick.Y = e.getY();
			break;

		case MotionEvent.ACTION_UP:
			//mGLSurfaceView.mRenderer.game.release = new vector2d(e.getX(), e.getY());
			mRenderer.game.pick.X = e.getX();
			mRenderer.game.pick.Y = e.getY();

			//mGLSurfaceView.mRenderer.game.FireCue();
			break;
		}
	}
	
	
	


}