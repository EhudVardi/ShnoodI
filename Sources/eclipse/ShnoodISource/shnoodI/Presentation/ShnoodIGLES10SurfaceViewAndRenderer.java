package shnoodI.Presentation;

import java.io.IOException;
import java.util.LinkedList;
import java.util.Vector;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Ball;
import shnoodI.Common.Collision;
import shnoodI.Common.CollisionBallToBallReaction;
import shnoodI.Common.CollisionTimeAndIndex;
import shnoodI.Common.Constants;
import shnoodI.Common.GamePlayerQueue;
import shnoodI.Common.GameState;
import shnoodI.Common.Player;
import shnoodI.Common.Pot;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.Wall;
import shnoodI.Common.vector2d;
import shnoodI.GLES.Quad;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.TexFont;
import shnoodI.GLES.Texture;
import shnoodI.GLES.TextureLoader;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Logic.ShnoodIPhysics;
import shnoodI.Presentation.R;
import shnoodI.PresentationLogic.GameController;
import shnoodI.PresentationLogic.GameControllerButton;
import shnoodI.PresentationLogic.GameControllerButton;
import shnoodI.PresentationLogic.GameControllerButtonRectangle;
import shnoodI.PresentationLogic.GameControllerButtonText;
import shnoodI.PresentationLogic.GameControllerRuler;
import shnoodI.PresentationLogic.ShnoodiGameAnimator;
import shnoodI.Sound.ShnoodIHandlerSoundPool;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.Rect;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class ShnoodIGLES10SurfaceViewAndRenderer extends GLSurfaceView implements GLSurfaceView.Renderer {

	
	private Context mContext;
	private ShnoodiOptions mOptions;
	private AudioManager mAudioManager;

	
	ShnoodiGameAnimator gameAnimator;
	

	public ShnoodIGLES10SurfaceViewAndRenderer(Context context, AudioManager audioManager, ShnoodiOptions options)
	{
		super(context);

		this.mContext = context;
		this.mOptions = options;
		this.mAudioManager = audioManager;
		
		setRenderer(this);
		setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
		
		gameAnimator = new ShnoodiGameAnimator();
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



