package com.shnoodi.game.presentationlogic.sound;

import java.util.HashMap;
import java.util.Vector;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;

public class ShnoodIHandlerSoundPool {
	private SoundPool SoundPool;
	private HashMap<Integer, Integer> SoundsMap;
	AudioManager mAudioManager;
	Vector<Integer> soundsIDs;

	public ShnoodIHandlerSoundPool(Context context, AudioManager audioManager,
			int[] soundResourceIDs) {
		this.mAudioManager = audioManager;

		SoundPool = new SoundPool(10, AudioManager.STREAM_SYSTEM, 100);
		SoundsMap = new HashMap<Integer, Integer>();

		for (int i = 0; i < soundResourceIDs.length; i++) {
			SoundsMap.put(i, SoundPool.load(context, soundResourceIDs[i], 1));
		}
	}

	public void playSound(int soundID, float soundSpeedFactor,
			float optionsVolumeFactor) {

		float streamVolumeCurrent = mAudioManager
				.getStreamVolume(AudioManager.STREAM_MUSIC);
		float streamVolumeMax = mAudioManager
				.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
		float volume = streamVolumeCurrent / streamVolumeMax
				* optionsVolumeFactor;

		SoundPool.play(SoundsMap.get(SoundsMap.keySet().toArray()[soundID]),
				volume, volume, 1, 0, soundSpeedFactor);
	}
}