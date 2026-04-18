package com.shnoodi.game.presentation.game;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.ShnoodIOptions;
import com.shnoodi.game.presentationlogic.ShnoodiGameAnimator;
import android.content.Context;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class ShnoodIGLES10SurfaceViewAndRenderer extends GLSurfaceView
		implements GLSurfaceView.Renderer {

	private Context mContext;
	private ShnoodIOptions mOptions;
	private AudioManager mAudioManager;

	ShnoodiGameAnimator gameAnimator;

	public ShnoodIGLES10SurfaceViewAndRenderer(Context context,
			AudioManager audioManager, ShnoodIOptions options) {
		super(context);

		this.mContext = context;
		this.mOptions = options;
		this.mAudioManager = audioManager;

		setEGLContextClientVersion(2);
		setRenderer(this);
		setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);

		gameAnimator = new ShnoodiGameAnimator();
	}

	public void onSurfaceCreated(GL10 gl, EGLConfig config) {
		gameAnimator.gameSurfaceCreated(gl, mContext, mAudioManager, mOptions,
				getWidth(), getHeight());
	}

	public void onSurfaceChanged(GL10 gl, int width, int height) {
		gameAnimator.gameSurfaceChanged(gl, width, height);
	}

	public void onDrawFrame(GL10 gl) {
		gameAnimator.gameMainLoop_syncToOneFrame(gl);

		this.requestRender();
	}

	@Override
	public boolean onTouchEvent(MotionEvent e) {
		gameAnimator.gameTouchInput(e);
		return true;
	}

}
