package shnoodI.PresentationLogic;

import java.util.EventObject;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.ShnoodIOptions;
import shnoodI.Common.vector2d;
import shnoodI.Interfaces.EventClassPlaySound;
import shnoodI.Interfaces.IEventListenerPlaySound;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.PLElements.UIElementNode;
import shnoodI.PLElements.UILayer;
import shnoodI.Presentation.R;
import shnoodI.Sound.ShnoodIHandlerSoundPool;
import android.content.Context;
import android.media.AudioManager;
import android.view.MotionEvent;

public class ShnoodiAnimator implements IEventListenerPlaySound{


	public ShnoodIGame game;



	public ShnoodIHandlerSoundPool SoundHandler;

	public ShnoodiRenderer gameRenderer;

	public ShnoodiGameControllerListener gameControllerInputListener;

	public ShnoodIOptions mOptions;

	long LastRenderTimeStamp = 0;
	protected double fps = 60;


	public void gameSurfaceCreated(GL10 gl, Context context,  AudioManager audioManager, ShnoodIOptions options, int width, int height) {

		mOptions = options;

		
		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});

		
		if (game == null) {
			//this.game = .createGameObject(options.rackSize, options.ballSize, 99, shnoodI.Common.Constants.friction, options.P1Name, options.P2Name, this, options.SelectedGameMode);
			this.game = ShnoodIFactory.initializeGameLogicObject(99, shnoodI.Common.Constants.friction, this);
			this.game = ShnoodIFactory.initializeGameObjects2Players(options.rackSize, options.ballSize, 99, options.P1Name, options.P2Name, game, options.SelectedGameMode);
		}
		
		gameRenderer = new ShnoodiRenderer(gl, context, width, height, game);
		
		gameControllerInputListener = new ShnoodiGameControllerListener(gameRenderer.GLESHandler, game, options);
		
		
		
		Vector<UILayer> gameDrawableControls = new Vector<UILayer>();
		for (UILayer layer : gameControllerInputListener.gameControllers) {
			gameDrawableControls.add(layer);
		}
		
		Vector<UILayer> menuDrawableControls = new Vector<UILayer>();
		for (UILayer layer : gameControllerInputListener.menuControllers) {
			menuDrawableControls.add(layer);
		}
		
		Vector<UILayer> mainButton = new Vector<UILayer>();
		mainButton.add(gameControllerInputListener.buttonMainMenuButton);
		
		gameRenderer.addControllersToLayers(gameDrawableControls, menuDrawableControls, mainButton);


	}

	
	public void gameSurfaceChanged(GL10 gl, int width, int height) {

		this.gameRenderer.GLESHandler.setViewOrthagonal(gl, width, height);
		//TODO: 3d view this.gameRenderer.GLESHandler.setViewPerspective(gl, width, height);
		
		this.gameRenderer.SurfaceSize = new vector2d(width, height);
	}


	public void gameMainLoop_syncToOneFrame(GL10 gl) {
		////main loop
		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.NANO_EPSILON) ;

		if (elapsed > frameTime)
		{
			game.DoGameLoop(mOptions);

			gameRenderer.renderScene(gl, game); LastRenderTimeStamp = System.nanoTime();

			gameControllerInputListener.controllersGameMainLoopResponse(game);
		}

	}

	
	public void gameTouchInput(MotionEvent e) {

		gameControllerInputListener.controllerTouchInput(e, new vector2d(e.getX(), gameRenderer.SurfaceSize.Y - e.getY()), game);
	}





	public void handlePlaySound(EventObject e)    {
		EventClassPlaySound event = (EventClassPlaySound)e;
		SoundHandler.playSound(event.soundID, 1.0f, ((float)mOptions.SoundsVolume * 0.01f) * event.volume);

	}

}
