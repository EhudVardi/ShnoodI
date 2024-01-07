package shnoodI.ShndI;

import java.util.Random;


import shnoodI.Common.ControllerButton;
import shnoodI.Common.ControllerRuler;
import shnoodI.Common.GameState;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.Window;
import android.view.WindowManager;

public class ShnoodIGLES10Activity extends Activity 
{
	private ShnoodIGLES10SurfaceView mGLSurfaceView;

	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		SetFullScreenMode();
		
		ShnoodiOptions options = new ShnoodiOptions();
		options.ReadOptions(this);
		
		
		
		mGLSurfaceView = new ShnoodIGLES10SurfaceView(this, (AudioManager)getSystemService(Context.AUDIO_SERVICE), options);
		setContentView(mGLSurfaceView);
		mGLSurfaceView.requestFocus();
		mGLSurfaceView.setFocusableInTouchMode(true);
		
		
	}

	@Override
	protected void onResume() {
		super.onResume();
		mGLSurfaceView.onResume();
	}

	@Override
	protected void onPause() {
		super.onPause();
		mGLSurfaceView.onPause();
	}


	
	private void SetFullScreenMode() {
		// Set fullscreen
		this.requestWindowFeature(Window.FEATURE_NO_TITLE); // (NEW)
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN); // (NEW)
		//
	}
	
	private void SetWindowMode() {
		// Set window
		this.requestWindowFeature(Window.FEATURE_CUSTOM_TITLE); // (NEW)
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN, WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN); // (NEW)
		//
	}

	

}


