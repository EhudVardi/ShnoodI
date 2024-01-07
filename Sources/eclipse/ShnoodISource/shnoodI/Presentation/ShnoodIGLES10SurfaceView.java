package shnoodI.Presentation;

import java.io.Serializable;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.vector2d;
import shnoodI.PresentationLogic.*;

import android.content.Context;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

class ShnoodIGLES10SurfaceView extends GLSurfaceView implements Serializable
{
	private static final long serialVersionUID = 3L;

	public ShnoodIGLES10Renderer mRenderer;
	public Context mContext;

	public ShnoodIGLES10SurfaceView(Context context, AudioManager audioManager, ShnoodiOptions options) 
	{
		super(context);

		this.mContext = context;
		this.mRenderer = new ShnoodIGLES10Renderer(mContext, audioManager, options, this);

		setRenderer(mRenderer);
		setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
		
	}


//	public void onSurfaceCreated(GL10 gl, EGLConfig config) { }
//
//	public void onSurfaceChanged(GL10 gl, int width, int height) { }
//
//	public boolean onTrackballEvent(MotionEvent e) { return true; }

//	@Override 
//	public boolean onTouchEvent(MotionEvent e) {
//
//
//		releaseAllUIControls();
//		vector2d Ct = new vector2d(e.getX(), getHeight() - e.getY());
//
//
//		vector2d ditTobuttonShowMenu = inCircleButtonRange(Ct, mRenderer.buttonShowMainMenu);
//
//		if (ditTobuttonShowMenu != null)
//		{
//			mRenderer.buttonShowMainMenu.PressButton();
//		}
//
//		if (!mRenderer.game.IsGameDynamic())
//		{
//
//			if (vector2d.Length(vector2d.Sub(mRenderer.game.pick, mRenderer.game.release)) == 0)
//			{
//				mRenderer.game.release.X = 0.0f;
//				mRenderer.game.release.Y = 80.0f;
//			}
//
//
//			vector2d ditTobuttonRotateStrongLeft = inCircleButtonRange(Ct, mRenderer.buttonRotateStrongLeft);
//			vector2d ditTobuttonRotateMediumLeft = inCircleButtonRange(Ct, mRenderer.buttonRotateMediumLeft);
//			vector2d ditTobuttonRotateMediumRight = inCircleButtonRange(Ct, mRenderer.buttonRotateMediumRight);
//			vector2d ditTobuttonRotateStrongRight = inCircleButtonRange(Ct, mRenderer.buttonRotateStrongRight);
//
//			double inRulerRange = InRulerRange(Ct, mRenderer.rulerFireStrength);
//
//			vector2d tableP1 = new vector2d((mRenderer.game.gameViewBounds.width() + mRenderer.game.gameViewBounds.left) / 2f, mRenderer.game.gameViewBounds.top);
//			vector2d tableP2 = new vector2d((mRenderer.game.gameViewBounds.width() + mRenderer.game.gameViewBounds.left) / 2f, mRenderer.game.gameViewBounds.bottom);
//			double inGameTableRange = inSegmentRange(Ct,  tableP1, tableP2, mRenderer.game.gameViewBounds.width() /2f);
//
//
//			if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
//			{
//				if (ditTobuttonRotateStrongLeft != null)
//				{
//					mRenderer.buttonRotateStrongLeft.PressButton();
//				}
//				else if (ditTobuttonRotateMediumLeft != null)
//				{
//					mRenderer.buttonRotateMediumLeft.PressButton();
//				}
//				else if (ditTobuttonRotateMediumRight != null)
//				{
//					mRenderer.buttonRotateMediumRight.PressButton();
//				}
//				else if (ditTobuttonRotateStrongRight != null)
//				{
//					mRenderer.buttonRotateStrongRight.PressButton();
//				}
//
//				else if (inRulerRange != -1f)
//				{
//					mRenderer.rulerFireStrength.Position = (float) (inRulerRange / mRenderer.rulerFireStrength.Length);
//				}
//				else if (inGameTableRange != -1f)
//				{
//					vector2d pickRelease = vector2d.Sub(Ct, vector2d.Add(mRenderer.game.bd.get(0).Location, new vector2d(mRenderer.game.gameViewBounds.left, mRenderer.game.gameViewBounds.top))).Normal().Scale(80f);
//
//					mRenderer.game.pick = new vector2d();
//					mRenderer.game.release = pickRelease;
//				}
//			}
//			else if (e.getAction() == MotionEvent.ACTION_UP)
//			{
//				if (inRulerRange != -1f)
//				{
//					mRenderer.rulerFireStrength.PressButton();
//				}
//			}
//
//		}
//		
//
//		return true;
//	}
//
//
//	private double InRulerRange(vector2d Ct, ControllerRuler ruler) {
//		vector2d P1 = ruler.Location; 
//		vector2d P2 = new vector2d(ruler.Location.X +  ruler.Length * Math.cos(ruler.Direction), ruler.Location.Y +  ruler.Length * Math.sin(ruler.Direction));
//		return inSegmentRange(Ct, P1, P2, ruler.Width);
//	}
//
//
//	
//	private double inTextButtonRange(vector2d Ct, ControllerButton button, float textNormalScaleHeight, float textNormalScaleLength) {
//
//		return inSegmentRange(Ct, new vector2d(button.Location.X, button.Location.Y + textNormalScaleHeight / 2f * button.Radious) , new vector2d(button.Location.X + textNormalScaleLength, button.Location.Y + textNormalScaleHeight / 2f), textNormalScaleHeight / 2f);
//
//	}
//
//	
//	
//	
//
//	
//	
//	private vector2d inCircleButtonRange(vector2d Ct, ControllerButton button) {
//		vector2d ans = vector2d.Sub(Ct, button.Location);
//		return ans.Length() < button.Radious ? ans : null;
//	}
//
//
//	private double inSegmentRange(vector2d Ct,vector2d P1,vector2d P2, double segmentWidth) {
//
//		vector2d P1Ct = vector2d.Sub(Ct, P1);
//		vector2d P2Ct = vector2d.Sub(Ct, P2);
//
//		vector2d P1P2n = vector2d.Sub(P2, P1).Normal();
//
//
//		double distFromStartPerp = vector2d.Dot(P1P2n, P1Ct);
//		double distFromEndPerp = vector2d.Dot(P1P2n, P2Ct);
//		double distFromRulerLine = Math.abs(vector2d.Dot(vector2d.LeftPerp(P1P2n), P1Ct));
//		Boolean inSegmentRange = distFromStartPerp > 0.0 && distFromEndPerp < 0.0  &&  distFromRulerLine < segmentWidth;
//
//		if (inSegmentRange)
//		{
//			return distFromStartPerp;
//		}
//		else
//		{
//			return  -1;
//		}
//	}
//	
//	private void releaseAllUIControls() {
//		mRenderer.buttonRotateStrongLeft.ReleaseButton();
//		mRenderer.buttonRotateMediumLeft.ReleaseButton();
//		mRenderer.buttonRotateMediumRight.ReleaseButton();
//		mRenderer.buttonRotateStrongRight.ReleaseButton();
//		mRenderer.buttonShowMainMenu.ReleaseButton();
//	}

	
}