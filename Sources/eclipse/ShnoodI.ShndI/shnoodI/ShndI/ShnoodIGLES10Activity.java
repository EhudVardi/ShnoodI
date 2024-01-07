package shnoodI.ShndI;

import java.util.Random;


import shnoodI.Common.ControllerButton;
import shnoodI.Common.ControllerRuler;
import shnoodI.Common.GameState;
import shnoodI.Common.ShnoodiOptions;
import shnoodI.Common.vector2d;
import shnoodI.Common.vector2dStatic;
import shnoodI.Logic.ShnoodIGame;
import shnoodI.Menu.Menu;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Window;
import android.view.WindowManager;

public class ShnoodIGLES10Activity extends Activity 
{
	private ShnoodIGLES10SurfaceView mGLSurfaceView;

	
//	@Override
//	protected void onCreate(Bundle savedInstanceState) {
//		super.onCreate(savedInstanceState);
//
//		SetFullScreenMode();
//		
//		ShnoodiOptions options = new ShnoodiOptions();
//		options.ReadOptions(this);
//		
//		mGLSurfaceView = new ShnoodIGLES10SurfaceView(this, (AudioManager)getSystemService(Context.AUDIO_SERVICE), options);
//		setContentView(mGLSurfaceView);
//		mGLSurfaceView.requestFocus();
//		mGLSurfaceView.setFocusableInTouchMode(true);
//		
//		
//	}

	@Override
	protected void onResume() {
		super.onResume();
		mGLSurfaceView.onResume();
		
	}

//	@Override
//	protected void onPause() {
//		super.onPause();
//		mGLSurfaceView.onPause();
//	}

	public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

		SetFullScreenMode();
		
		ShnoodiOptions options = new ShnoodiOptions();
		options.ReadOptions(this);
		
		mGLSurfaceView = new ShnoodIGLES10SurfaceView(this, (AudioManager)getSystemService(Context.AUDIO_SERVICE), options);
		setContentView(mGLSurfaceView);
		mGLSurfaceView.requestFocus();
		mGLSurfaceView.setFocusableInTouchMode(true);
		
		if(savedInstanceState != null && !savedInstanceState.isEmpty()) {
            ShnoodIGame restoredGame = (ShnoodIGame) savedInstanceState.getSerializable("laststate");
            this.mGLSurfaceView.mRenderer.game = restoredGame;
        }
             
    }
   
    protected void onPause() {
    	
		super.onPause();
		mGLSurfaceView.onPause();
		
        Bundle b = new Bundle();
        b.putSerializable("laststate", this.mGLSurfaceView.mRenderer.game);
        //onSaveInstanceState(b);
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
	
	
//	@Override
//	public void onBackPressed() {
//		
//		GoToInGameMenu();
//
//		//super.onBackPressed();
//	}

	private void GoToInGameMenu() {
		Intent InGameMenuIntent = new Intent(ShnoodIGLES10Activity.this,shnoodI.Menu.Menu.class);
		InGameMenuIntent.putExtra("isInGameMenu", true);
		InGameMenuIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		//startActivity(InGameMenuIntent);
		
		final int request=2;
		startActivityForResult(InGameMenuIntent, request);
		
	}

	

    
//	@Override
//	public void onSaveInstanceState(Bundle savedInstanceState) {
//	  super.onSaveInstanceState(savedInstanceState);
//	  // Save UI state changes to the savedInstanceState.
//	  // This bundle will be passed to onCreate if the process is
//	  // killed and restarted.
//	  savedInstanceState.putBoolean("MyBoolean", true);
//	  savedInstanceState.putDouble("myDouble", 1.9);
//	  savedInstanceState.putInt("MyInt", 1);
//	  savedInstanceState.putString("MyString", "Welcome back to Android");
//	  // etc.
//	}
//
//	@Override
//	public void onRestoreInstanceState(Bundle savedInstanceState) {
//	  super.onRestoreInstanceState(savedInstanceState);
//	  // Restore UI state from the savedInstanceState.
//	  // This bundle has also been passed to onCreate.
//	  boolean myBoolean = savedInstanceState.getBoolean("MyBoolean");
//	  double myDouble = savedInstanceState.getDouble("myDouble");
//	  int myInt = savedInstanceState.getInt("MyInt");
//	  String myString = savedInstanceState.getString("MyString");
//	}

	
	
}


