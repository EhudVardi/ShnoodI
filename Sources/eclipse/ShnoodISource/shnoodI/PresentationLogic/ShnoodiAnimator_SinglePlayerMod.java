package shnoodI.PresentationLogic;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.ShnoodiOptions;
import shnoodI.Interfaces.IEventListenerPlaySound;
import android.content.Context;
import android.media.AudioManager;


public class ShnoodiAnimator_SinglePlayerMod extends ShnoodiAnimator implements IEventListenerPlaySound{

	
	public void gameSurfaceCreated(GL10 gl, Context context,  AudioManager audioManager, ShnoodiOptions options, int width, int height) {

		super.gameSurfaceCreated(gl, context, audioManager, options, width, height);
		
		//remove second player for single player game. all balls should stay the same
		game.turnQueue.turn.remove(game.turnQueue.getPlayersAsArray()[1]);
	}



}
