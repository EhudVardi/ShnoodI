package shnoodI.PresentationLogic;

import java.util.EventObject;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.EventListenerPlaySound;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.vector2d;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Presentation.R;
import shnoodI.Sound.ShnoodIHandlerSoundPool;
import android.content.Context;
import android.media.AudioManager;
import android.view.MotionEvent;


public class ShnoodiAnimator_SinglePlayerMod extends ShnoodiAnimator implements EventListenerPlaySound{

	
	public ShnoodiRenderer_SinglePlayerMod gameRendererSinglePlayer;


	public void gameSurfaceCreated(GL10 gl, Context context,  AudioManager audioManager, ShnoodiOptions options, int width, int height) {

		mOptions = options;
		
		gameRendererSinglePlayer = new ShnoodiRenderer_SinglePlayerMod(gl, context, width, height);
		
		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});

		if (game == null) game = ShnoodIFactory.initGameObject(options.rackSize, options.ballSize, options.P1Name, options.P2Name, this);
		
		gameControllerInputListener = new ShnoodiGameControllerListener(gameRendererSinglePlayer.GLESHandler, game);
	}

	public void gameSurfaceChanged(GL10 gl, int width, int height) {

		this.gameRendererSinglePlayer.GLESHandler.setViewOrthagonal(gl, width, height);

		this.gameRendererSinglePlayer.SurfaceSize = new vector2d(width, height);
	}


	
	public void gameMainLoop_syncToOneFrame(GL10 gl) {
		////main loop
		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.NANO_EPSILON) ;

		if (elapsed > frameTime)
		{
			game.DoGameLoop(mOptions);

			gameRendererSinglePlayer.drawGLMain(gl, game, mOptions, gameControllerInputListener.allControllers);
			LastRenderTimeStamp = System.nanoTime();

			gameControllerInputListener.controllersInputRespond(game);
		}
		
	}

	public void gameTouchInput(MotionEvent e) {
		
		gameControllerInputListener.controllerTouchInput(e, new vector2d(e.getX(), gameRendererSinglePlayer.SurfaceSize.Y - e.getY()), game);
	}




}
