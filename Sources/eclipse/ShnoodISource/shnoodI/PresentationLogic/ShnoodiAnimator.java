package shnoodI.PresentationLogic;

import java.util.EventObject;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.EventListenerPlaySound;
import shnoodI.Common.EventClassPlaySound;
import shnoodI.Common.IDrawMyself;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.vector2d;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Presentation.R;
import shnoodI.Sound.ShnoodIHandlerSoundPool;
import android.content.Context;
import android.media.AudioManager;
import android.view.MotionEvent;

public class ShnoodiAnimator implements EventListenerPlaySound{


	public ShnoodIGame game;



	public ShnoodIHandlerSoundPool SoundHandler;

	public ShnoodiRenderer gameRenderer;

	public ShnoodiGameControllerListener gameControllerInputListener;


	public ShnoodiOptions mOptions;

	long LastRenderTimeStamp = 0;
	protected double fps = 60;


	public void gameSurfaceCreated(GL10 gl, Context context,  AudioManager audioManager, ShnoodiOptions options, int width, int height) {

		mOptions = options;

		gameRenderer = new ShnoodiRenderer(gl, context, width, height);

		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});

		if (game == null) this.game = ShnoodIFactory.initGameObject(options.rackSize, options.ballSize, 99, shnoodI.Common.Constants.friction, options.P1Name, options.P2Name, this);

		gameControllerInputListener = new ShnoodiGameControllerListener(gameRenderer.GLESHandler, game);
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

			Vector<IDrawMyself> drawableObjects = new Vector<IDrawMyself>();
			for (GameController controller : gameControllerInputListener.allControllers) {
				drawableObjects.add(controller);
			}
			
			gameRenderer.drawGLMain(gl, game, mOptions, drawableObjects);
			LastRenderTimeStamp = System.nanoTime();

			gameControllerInputListener.controllersInputRespond(game);
		}

	}

	public void gameTouchInput(MotionEvent e) {

		gameControllerInputListener.controllerTouchInput(e, new vector2d(e.getX(), gameRenderer.SurfaceSize.Y - e.getY()), game);
	}





	//implement the required method(s) of the interface
	public void handlePlaySound(EventObject e)    {
		// handle the event any way you see fit
		EventClassPlaySound event = (EventClassPlaySound)e;
		SoundHandler.playSound(event.soundID, 1.0f, ((float)mOptions.SoundsVolume * 0.01f) * event.volume);

	}

}
