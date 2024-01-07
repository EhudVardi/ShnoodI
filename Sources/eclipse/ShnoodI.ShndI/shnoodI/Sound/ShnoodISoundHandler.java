package shnoodI.Sound;

import java.util.HashMap;

import shnoodI.Menu.R;
import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;

public class ShnoodISoundHandler
{
	private SoundPool SoundPool;
	private HashMap<Integer, Integer> SoundsMap;
	public int SOUND_1_ID=1;
	public int SOUND_2_ID=2;
	AudioManager mAudioManager;

	
	public ShnoodISoundHandler(Context context, AudioManager audioManager)
	{
		this.mAudioManager = audioManager;
		
		SoundPool = new SoundPool(4, AudioManager.STREAM_MUSIC, 100);
		SoundsMap = new HashMap<Integer, Integer>();
		//soundsMap.put(SOUND1, soundPool.load(mContext, R.raw.sound_poolshot_hifi, 1));
		SoundsMap.put(SOUND_1_ID, SoundPool.load(context, R.raw.pool_ball_hit_light, 1));
		SoundsMap.put(SOUND_2_ID, SoundPool.load(context, R.raw.pool_ball_hit_hard, 1));

	}
	public void playSound(int soundID, float soundSpeedFactor, float optionsVolumeFactor) {
		float streamVolumeCurrent = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
		float streamVolumeMax = mAudioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
		float volume = streamVolumeCurrent / streamVolumeMax; 
		
		float volume1 = volume * optionsVolumeFactor;

		SoundPool.play(SoundsMap.get(soundID), volume1, volume1, 1, 0, soundSpeedFactor);
	}
}