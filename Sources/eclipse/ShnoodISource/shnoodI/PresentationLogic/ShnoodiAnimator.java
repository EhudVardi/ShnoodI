package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.IPlaySound;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.Logic.ShnoodIFactory;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Presentation.R;
import shnoodI.Sound.ShnoodIHandlerSoundPool;
import android.content.Context;
import android.media.AudioManager;
import android.view.MotionEvent;

public class ShnoodiAnimator implements IPlaySound{


	public ShnoodIGame game;

	public ShnoodIHandlerSoundPool SoundHandler;

	public ShnoodIHandlerGLES GLESHandler;

	public ShnoodiRenderer gameRenderer;

	public ShnoodiControllerInputListener gameControllerInputListener;
	
	
	private ShnoodiOptions mOptions;

	long LastRenderTimeStamp = 0;
	private double fps = 60;


	public void gameSurfaceCreated(GL10 gl, Context context,  AudioManager audioManager, ShnoodiOptions options, int width, int height) {

		mOptions = options;
		
		gameRenderer = new ShnoodiRenderer(width, height);
		
		GLESHandler = new ShnoodIHandlerGLES(gl, context);

		SoundHandler = new ShnoodIHandlerSoundPool(context, audioManager, new int[] { R.raw.pool_ball_hit_light , R.raw.pool_ball_hit_hard , R.raw.sound_poolshot_hifi});


		//init game object
		if (this.game == null)
		{
			this.game = ShnoodIFactory.initGameObject(options.rackSize, options.ballSize, options.P1Name, options.P2Name);
			this.game.soundRequestListener = this;
		}

		//init game ui
		gameControllerInputListener.initGameControllers(width, height, GLESHandler, game);
	}

	public void gameSurfaceChanged(GL10 gl, int width, int height) {

		this.GLESHandler.setViewOrthagonal(gl, width, height);

		this.gameRenderer.SurfaceSize = new vector2d(width, height);
	}


	
	public void gameMainLoop_syncToOneFrame(GL10 gl) {
		////main loop
		double elapsed = System.nanoTime() - LastRenderTimeStamp;
		double frameTime = 1.0 / (fps * shnoodI.Common.Constants.NANO_EPSILON) ;

		if (elapsed > frameTime)
		{
			game.DoGameLoop(mOptions);

			gameRenderer.drawGLMain(gl, GLESHandler, this.game, mOptions, gameControllerInputListener.allControllers);
			LastRenderTimeStamp = System.nanoTime();

			gameControllerInputListener.gameControllersInputRespond(game);
		}
		
	}

	public void gameTouchInput(MotionEvent e) {
		
		gameControllerInputListener.lastTouchRealPoint = new vector2d(e.getX(), this.gameRenderer.SurfaceSize.Y - e.getY());
		gameControllerInputListener.touchInput(e, game);
	}







	public void playSound(int soundID) {
		SoundHandler.playSound(soundID, 1.0f, (float)mOptions.SoundsVolume / 100f);
	}





}
