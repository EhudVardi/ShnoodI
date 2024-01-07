package shnoodI.Presentation;

import java.util.HashMap;
import java.util.Vector;

import shnoodI.Menu.R;
import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;

public class ShnoodISoundHandler
{
	private SoundPool SoundPool;
	private HashMap<Integer, Integer> SoundsMap;
	//public int SOUND_1_ID=1;
	//public int SOUND_2_ID=2;
	AudioManager mAudioManager;
	Vector<Integer> soundsIDs; 
	
//	public ShnoodISoundHandler(Context context, AudioManager audioManager)
//	{
//		this.mAudioManager = audioManager;
//		
//		SoundPool = new SoundPool(4, AudioManager.STREAM_MUSIC, 100);
//		SoundsMap = new HashMap<Integer, Integer>();
//		//soundsMap.put(SOUND1, soundPool.load(mContext, R.raw.sound_poolshot_hifi, 1));
//		SoundsMap.put(SOUND_1_ID, SoundPool.load(context, R.raw.pool_ball_hit_light, 1));
//		SoundsMap.put(SOUND_2_ID, SoundPool.load(context, R.raw.pool_ball_hit_hard, 1));
//	}
	
	public ShnoodISoundHandler(Context context, AudioManager audioManager, int[] soundResourceIDs)
	{
		this.mAudioManager = audioManager;
		
		SoundPool = new SoundPool(10, AudioManager.STREAM_SYSTEM, 100);
		SoundsMap = new HashMap<Integer, Integer>();
		
		for (int i = 0; i < soundResourceIDs.length; i++) 
		{
			SoundsMap.put(i, SoundPool.load(context, soundResourceIDs[i], 1));
		}
	}
	
	public void playSound(int soundID, float soundSpeedFactor, float optionsVolumeFactor) {
		
		float streamVolumeCurrent = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
		float streamVolumeMax = mAudioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
		float volume = streamVolumeCurrent / streamVolumeMax * optionsVolumeFactor; 
		
		SoundPool.play(SoundsMap.get(SoundsMap.keySet().toArray()[soundID]), volume, volume, 1, 0, soundSpeedFactor);
	}
}