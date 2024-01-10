package shnoodI.PresentationLogic;

import java.util.EventObject;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.ShnoodIOptions;
import shnoodI.Common.Enums.GameMode;
import shnoodI.Common.Events.EventClassPlaySound;
import shnoodI.Common.Events.IEventListenerPlaySound;
import shnoodI.Common.Geometry.Vector2d;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Presentation.R;
import shnoodI.PresentationLogic.Sound.ShnoodIHandlerSoundPool;
import shnoodI.PresentationLogic.UIElements.UILayer;
import android.content.Context;
import android.media.AudioManager;
import android.view.MotionEvent;

public class ShnoodiGameAnimator implements IEventListenerPlaySound {

	public ShnoodIGame game;

	public ShnoodIHandlerSoundPool SoundHandler;

	public ShnoodiGameRenderer gameRenderer;

	public ShnoodiGameControllerListener gameControllerInputListener;

	public ShnoodIOptions mOptions;

	long LastRenderTimeStamp = 0;
	protected double fps = 60;

	public void gameSurfaceCreated(GL10 gl, Context context,
			AudioManager audioManager, ShnoodIOptions options, int width,
			int height) {

		mOptions = options;

		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager,
				new int[] { R.raw.pool_ball_hit_light,
						R.raw.pool_ball_hit_hard, R.raw.sound_poolshot_hifi });

		if (game == null) {
			// this.game = .createGameObject(options.rackSize, options.ballSize,
			// 99, shnoodI.Common.Constants.friction, options.P1Name,
			// options.P2Name, this, options.SelectedGameMode);
			this.game = ShnoodIFactory.initializeGameLogicObject(99,
					shnoodI.Common.Constants.Values.friction, this);

			if (mOptions.SelectedGameMode == GameMode.Single)
				game = ShnoodIFactory.initializeGameObjects1Player(
						mOptions.rackSize, mOptions.ballSize, 99,
						mOptions.P1Name, game, mOptions.SelectedGameMode);
			else if (mOptions.SelectedGameMode == GameMode.Multi)
				game = ShnoodIFactory.initializeGameObjects2Players(
						mOptions.rackSize, mOptions.ballSize, 99,
						mOptions.P1Name, mOptions.P2Name, game,
						mOptions.SelectedGameMode);
			else if (mOptions.SelectedGameMode == GameMode.ShnoodI)
				game = ShnoodIFactory.initializeGameObjectsShnoodI(
						mOptions.rackSize, mOptions.ballSize, 20, "ShnoodI",
						game, mOptions.SelectedGameMode);

		}

		gameRenderer = new ShnoodiGameRenderer(gl, context, width, height, game);

		gameControllerInputListener = new ShnoodiGameControllerListener(
				gameRenderer.GLESHandler, gameRenderer.SurfaceSize, game,
				options);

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

		gameRenderer.addControllersToLayers(gameDrawableControls,
				menuDrawableControls, mainDrawableControls);

	}

	public void gameSurfaceChanged(GL10 gl, int width, int height) {

		this.gameRenderer.GLESHandler.setViewOrthagonal(gl, width, height);
		// this.gameRenderer.GLESHandler.setViewPerspective(gl, width, height);

		this.gameRenderer.SurfaceSize = new Vector2d(width, height);
	}

	public void gameMainLoop_syncToOneFrame(GL10 gl) {
		// //main loop
		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.Values.NANO_EPSILON);

		if (elapsed > frameTime) {
			game.DoSingleGameFrameLoop(mOptions);

			gameRenderer.renderScene(gl, game);
			LastRenderTimeStamp = System.nanoTime();

			gameControllerInputListener.controllersGameMainLoopResponse(game);
		}

	}

	public void gameTouchInput(MotionEvent e) {

		// vector2d touchPointAtNormalAlign = new vector2d(e.getX(),
		// gameRenderer.SurfaceSize.Y - e.getY());
		gameControllerInputListener.controllerTouchInput(e,
				gameRenderer.SurfaceSize, game);
	}

	public void handlePlaySound(EventObject e) {
		EventClassPlaySound event = (EventClassPlaySound) e;
		SoundHandler.playSound(event.soundID, 1.0f,
				((float) mOptions.SoundsVolume * 0.01f) * event.volume);

	}

}
