package shnoodI.ShndI;

import java.util.Random;


import shnoodI.Common.ControllerButton;
import shnoodI.Common.ControllerRuler;
import shnoodI.Common.GameState;
import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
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

		SetFullScreenMode();
		
		mGLSurfaceView = new ShnoodIGLES10SurfaceView(this, (AudioManager)getSystemService(Context.AUDIO_SERVICE));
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
			
			Boolean ditTobuttonShowMenu = inCircleButtonRange(e.getX(),e.getY(), mGLSurfaceView.mRenderer.buttonShowMainMenu);
			
			
			if (mGLSurfaceView.mRenderer.game.gameState == GameState.Menu)
			{
				
				Boolean inMenuButtonOption_StartNewGame_Range = inSegmentRange(Ct, new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_StartNewGame.Location.X, mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_StartNewGame.Location.Y)  , new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_StartNewGame.Location.X + mGLSurfaceView.mRenderer.font.GetTextLength(mGLSurfaceView.mRenderer.buttonMenuOption_StartNewGame.Text), mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_StartNewGame.Location.Y), (float)mGLSurfaceView.mRenderer.font.GetTextHeight() / 2f);
				Boolean inMenuButtonOption_ResumeGame_Range = inSegmentRange(Ct, new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_ResumeGame.Location.X, mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_ResumeGame.Location.Y)  , new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_ResumeGame.Location.X + mGLSurfaceView.mRenderer.font.GetTextLength(mGLSurfaceView.mRenderer.buttonMenuOption_ResumeGame.Text), mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_ResumeGame.Location.Y), (float)mGLSurfaceView.mRenderer.font.GetTextHeight() / 2f);
				Boolean inMenuButtonOption_Settings_Range = inSegmentRange(Ct, new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_Settings.Location.X, mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_Settings.Location.Y)  , new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_Settings.Location.X + mGLSurfaceView.mRenderer.font.GetTextLength(mGLSurfaceView.mRenderer.buttonMenuOption_Settings.Text), mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_Settings.Location.Y), (float)mGLSurfaceView.mRenderer.font.GetTextHeight() / 2f);
				Boolean inMenuButtonOption_Credits_Range = inSegmentRange(Ct, new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_Credits.Location.X, mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_Credits.Location.Y)  , new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_Credits.Location.X + mGLSurfaceView.mRenderer.font.GetTextLength(mGLSurfaceView.mRenderer.buttonMenuOption_Credits.Text), mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_Credits.Location.Y), (float)mGLSurfaceView.mRenderer.font.GetTextHeight() / 2f);
				Boolean inMenuButtonOption_Exit_Range = inSegmentRange(Ct, new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_Exit.Location.X, mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_Exit.Location.Y)  , new vector2d(mGLSurfaceView.mRenderer.buttonMenuOption_Exit.Location.X + mGLSurfaceView.mRenderer.font.GetTextLength(mGLSurfaceView.mRenderer.buttonMenuOption_Exit.Text), mGLSurfaceView.getHeight() - mGLSurfaceView.mRenderer.buttonMenuOption_Exit.Location.Y), (float)mGLSurfaceView.mRenderer.font.GetTextHeight() / 2f);
				
				if (inMenuButtonOption_StartNewGame_Range)
				{
					mGLSurfaceView.mRenderer.buttonMenuOption_StartNewGame.PressButton();
				}
				else if (inMenuButtonOption_ResumeGame_Range)
				{
					mGLSurfaceView.mRenderer.buttonMenuOption_ResumeGame.PressButton();
				}
				else if (inMenuButtonOption_Settings_Range)
				{
					mGLSurfaceView.mRenderer.buttonMenuOption_Settings.PressButton();
				}
				else if (inMenuButtonOption_Credits_Range)
				{
					mGLSurfaceView.mRenderer.buttonMenuOption_Credits.PressButton();
				}
				else if (inMenuButtonOption_Exit_Range)
				{
					mGLSurfaceView.mRenderer.buttonMenuOption_Exit.PressButton();
				}
				
			}
			else if (!mGLSurfaceView.mRenderer.game.IsGameDynamic())
			{
				if (vector2dStatic.Length(vector2dStatic.Sub(mGLSurfaceView.mRenderer.game.pick, mGLSurfaceView.mRenderer.game.release)) == 0)
				{
					mGLSurfaceView.mRenderer.game.release.X = 0.0f;
					mGLSurfaceView.mRenderer.game.release.Y = -80.0f;
				}

				
				Boolean ditTobuttonRotateStrongLeft = inCircleButtonRange(e.getX(),e.getY(), mGLSurfaceView.mRenderer.buttonRotateStrongLeft);
				Boolean ditTobuttonRotateMediumLeft = inCircleButtonRange(e.getX(),e.getY(), mGLSurfaceView.mRenderer.buttonRotateMediumLeft);
				Boolean ditTobuttonRotateMediumRight = inCircleButtonRange(e.getX(),e.getY(), mGLSurfaceView.mRenderer.buttonRotateMediumRight);
				Boolean ditTobuttonRotateStrongRight = inCircleButtonRange(e.getX(),e.getY(), mGLSurfaceView.mRenderer.buttonRotateStrongRight);
				Boolean ditTobuttonFireCue = inCircleButtonRange(e.getX(),e.getY(), mGLSurfaceView.mRenderer.buttonFireCue);
				
				
				ControllerRuler ruler = mGLSurfaceView.mRenderer.rulerFireStrength;

				vector2d P1 = ruler.Location; 
				vector2d P2 = new vector2d(ruler.Location.X +  ruler.Length * Math.cos(ruler.Direction), ruler.Location.Y +  ruler.Length * Math.sin(ruler.Direction));

				double inRulerRange = inRulerRange(Ct, P1, P2, ruler.Width);

				vector2d tableP1 = new vector2d(mGLSurfaceView.mRenderer.game.maxX / 2f, 0);
				vector2d tableP2 = new vector2d(mGLSurfaceView.mRenderer.game.maxX / 2f, mGLSurfaceView.mRenderer.game.maxY);
				Boolean inGameTableRange = inSegmentRange(Ct,  tableP1, tableP2, mGLSurfaceView.mRenderer.game.maxX /2f);

				
				
				if (ditTobuttonRotateStrongLeft)
				{
					mGLSurfaceView.mRenderer.buttonRotateStrongLeft.PressButton();
				}
				else if (ditTobuttonRotateMediumLeft)
				{
					mGLSurfaceView.mRenderer.buttonRotateMediumLeft.PressButton();
				}
				else if (ditTobuttonRotateMediumRight)
				{
					mGLSurfaceView.mRenderer.buttonRotateMediumRight.PressButton();
				}
				else if (ditTobuttonRotateStrongRight)
				{
					mGLSurfaceView.mRenderer.buttonRotateStrongRight.PressButton();
				}
				else if (ditTobuttonFireCue)
				{
					mGLSurfaceView.mRenderer.buttonFireCue.PressButton();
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
			

			if (ditTobuttonShowMenu)
			{
				mGLSurfaceView.mRenderer.NewGameButtonPressMomentTimeStamp = System.nanoTime();
				mGLSurfaceView.mRenderer.buttonShowMainMenu.PressButton();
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

	
	
	private void SetFullScreenMode() {
		// Set fullscreen
		this.requestWindowFeature(Window.FEATURE_NO_TITLE); // (NEW)
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN); // (NEW)
		//
	}
	
	private void SetWindowMode() {
		// Set window
		this.requestWindowFeature(Window.FEATURE_CUSTOM_TITLE); // (NEW)
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN, WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN); // (NEW)
		//
	}

	
	private void releaseAllUIControls() {
		mGLSurfaceView.mRenderer.buttonRotateStrongLeft.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonRotateMediumLeft.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonRotateMediumRight.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonRotateStrongRight.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonFireCue.ReleaseButton();
		mGLSurfaceView.mRenderer.buttonShowMainMenu.ReleaseButton();
	}

	
	private void oldTouchRespondFunction(MotionEvent e) {
		//pick-move-release touch selector
		//vector2d touchLocation = new vector2d(-e.getX(), e.getY());
		switch (e.getAction()) {

		case MotionEvent.ACTION_DOWN:
			//mGLSurfaceView.game.pick = new vector2d(e.getX(), e.getY());
			//mGLSurfaceView.game.release = new vector2d(e.getX(), e.getY());

			mGLSurfaceView.mRenderer.game.pick.X = e.getX();
			mGLSurfaceView.mRenderer.game.pick.Y = e.getY();
			mGLSurfaceView.mRenderer.game.release.X = e.getX();
			mGLSurfaceView.mRenderer.game.release.Y = e.getY();

			break;

		case MotionEvent.ACTION_MOVE:
			//mGLSurfaceView.game.release = new vector2d(e.getX(), e.getY());

			mGLSurfaceView.mRenderer.game.pick.X = e.getX();
			mGLSurfaceView.mRenderer.game.pick.Y = e.getY();
			break;

		case MotionEvent.ACTION_UP:
			//mGLSurfaceView.mRenderer.game.release = new vector2d(e.getX(), e.getY());
			mGLSurfaceView.mRenderer.game.pick.X = e.getX();
			mGLSurfaceView.mRenderer.game.pick.Y = e.getY();

			//mGLSurfaceView.mRenderer.game.FireCue();
			break;
		}
	}

}


