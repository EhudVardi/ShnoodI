package com.shnoodi.game.presentationlogic;

import java.util.EventObject;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.ShnoodIOptions;
import com.shnoodi.game.common.enums.GameMode;
import com.shnoodi.game.common.events.EventClassPlaySound;
import com.shnoodi.game.common.events.IEventListenerPlaySound;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.logic.IGameFactory;
import com.shnoodi.game.logic.ShnoodIFactory;
import com.shnoodi.game.logic.ShnoodIGame;
import com.shnoodi.game.R;
import com.shnoodi.game.presentationlogic.sound.ShnoodIHandlerSoundPool;
import com.shnoodi.game.presentationlogic.uielements.UILayer;
import android.content.Context;
import android.media.AudioManager;
import android.view.MotionEvent;

public class ShnoodiGameAnimator implements IEventListenerPlaySound{

	public ShnoodIGame game;
	private IGameFactory factory = ShnoodIFactory.INSTANCE;

	public void setFactory(IGameFactory factory) {
		this.factory = factory;
	}
	public ShnoodIHandlerSoundPool SoundHandler;
	public ShnoodiGameRenderer gameRenderer;
	public ShnoodiGameControllerListener gameControllerInputListener;

	public ShnoodIOptions mOptions;

	long LastRenderTimeStamp = 0;
	protected double fps = 60;


	public void gameSurfaceCreated(GL10 gl, Context context,  AudioManager audioManager, ShnoodIOptions options, int width, int height) {

		mOptions = options;

		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});

		Vector2d surfaceSize = new Vector2d(width, height);
		double avgRatio = (surfaceSize.X / com.shnoodi.game.common.constants.Values.referenceSurfaceSize.X
				+ surfaceSize.Y / com.shnoodi.game.common.constants.Values.referenceSurfaceSize.Y) / 2.0;
		com.shnoodi.game.common.constants.Values.cueSpeedHintLength = (float)(67f * avgRatio);

		if (game == null) {
			this.game = factory.initializeGameLogicObject(com.shnoodi.game.common.constants.Values.initialHealthPointsPerBall, com.shnoodi.game.common.constants.Values.friction, this);

			if (mOptions.SelectedGameMode == GameMode.Single)
				game = factory.initializeGameObjects1Player(mOptions.rackSize, mOptions.ballSize, com.shnoodi.game.common.constants.Values.initialHealthPointsPerBall, mOptions.P1Name, surfaceSize, game);
			else if (mOptions.SelectedGameMode == GameMode.Multi)
				game = factory.initializeGameObjects2Players(mOptions.rackSize, mOptions.ballSize, com.shnoodi.game.common.constants.Values.initialHealthPointsPerBall, mOptions.P1Name, mOptions.P2Name, surfaceSize, game);
			else if (mOptions.SelectedGameMode == GameMode.ShnoodI)
				game = factory.initializeGameObjectsShnoodI(mOptions.rackSize, mOptions.ballSize, com.shnoodi.game.common.constants.Values.initialHealthPointsPerBall, "ShnoodI", surfaceSize, game);
		}
		
		gameRenderer = new ShnoodiGameRenderer(gl, context, width, height, game);
		gameControllerInputListener = new ShnoodiGameControllerListener(gameRenderer.GLESHandler, gameRenderer.SurfaceSize, game, options);
		
		Vector<UILayer> gameDrawableControls = new Vector<UILayer>();
		for (UILayer layer : gameControllerInputListener.controllerLayer_game) {
			gameDrawableControls.add(layer);
		}
		Vector<UILayer> menuDrawableControls = new Vector<UILayer>();
		for (UILayer layer : gameControllerInputListener.controllerLayer_menu) {
			menuDrawableControls.add(layer);
		}
		Vector<UILayer> mainDrawableControls = new Vector<UILayer>();
		for (UILayer layer : gameControllerInputListener.controllerLayer_main) {
			mainDrawableControls.add(layer);
		}
		
		gameRenderer.addControllersToLayers(gameDrawableControls, menuDrawableControls, mainDrawableControls);
	}

	
	public void gameSurfaceChanged(GL10 gl, int width, int height) {

		this.gameRenderer.GLESHandler.setViewOrthagonal(gl, width, height);
		//this.gameRenderer.GLESHandler.setViewPerspective(gl, width, height);
		this.gameRenderer.SurfaceSize = new Vector2d(width, height);
	}


	public void gameMainLoop_syncToOneFrame(GL10 gl) {
		////main loop
		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * com.shnoodi.game.common.constants.Values.NANO_EPSILON) ;
		if (elapsed > frameTime)
		{
			game.DoSingleGameFrameLoop(mOptions);
			gameRenderer.renderScene(gl, game); LastRenderTimeStamp = System.nanoTime();
			gameControllerInputListener.controllersGameMainLoopResponse(game);
		}
	}

	public void gameTouchInput(MotionEvent e) {
		gameControllerInputListener.controllerTouchInput(e, gameRenderer.SurfaceSize, game);
	}
	
	public void handlePlaySound(EventObject e)    {
		EventClassPlaySound event = (EventClassPlaySound)e;
		SoundHandler.playSound(event.soundID, 1.0f, ((float)mOptions.SoundsVolume * 0.01f) * event.volume);
	}
}
