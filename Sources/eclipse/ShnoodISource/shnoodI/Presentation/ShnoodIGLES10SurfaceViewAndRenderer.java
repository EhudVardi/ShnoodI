package shnoodI.Presentation;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.GameMode;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.PresentationLogic.ShnoodiAnimator;
import shnoodI.PresentationLogic.ShnoodiAnimator_SinglePlayerMod;
import android.content.Context;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class ShnoodIGLES10SurfaceViewAndRenderer extends GLSurfaceView implements GLSurfaceView.Renderer {

	
	private Context mContext;
	private ShnoodiOptions mOptions;
	private AudioManager mAudioManager;

	
	ShnoodiAnimator gameAnimator;
	

	public ShnoodIGLES10SurfaceViewAndRenderer(Context context, AudioManager audioManager, ShnoodiOptions options)
	{
		super(context);

		this.mContext = context;
		this.mOptions = options;
		this.mAudioManager = audioManager;
		
		setRenderer(this);
		//setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
		
		if (mOptions.SelectedGameMode == GameMode.Multi)
			gameAnimator = new ShnoodiAnimator();
		else 
			gameAnimator = new ShnoodiAnimator_SinglePlayerMod();
	}

	public void onSurfaceCreated(GL10 gl, EGLConfig config) 
	{
		gameAnimator.gameSurfaceCreated(gl, mContext, mAudioManager, mOptions, getWidth(), getHeight());
	}

	public void onSurfaceChanged(GL10 gl, int width, int height) 
	{
		gameAnimator.gameSurfaceChanged(gl, width, height);
	}

	public void onDrawFrame(GL10 gl) 
	{
		gameAnimator.gameMainLoop_syncToOneFrame(gl);
		//gameAnimator.gameMainLoop_stepByStep(gl); 
	}

	@Override
	public boolean onTouchEvent(MotionEvent e) {
		gameAnimator.gameTouchInput(e);
		return true;
	}


	
}



