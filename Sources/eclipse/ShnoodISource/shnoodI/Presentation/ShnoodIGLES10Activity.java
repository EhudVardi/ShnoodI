package shnoodI.Presentation;

import shnoodI.Common.ShnoodiOptions;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;

public class ShnoodIGLES10Activity extends Activity 
{
	private ShnoodIGLES10SurfaceViewAndRenderer mSurfaceViewAndRenderer;
//	private Bundle mSavedInstanceState;
	
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		SetFullScreenMode();

		ShnoodiOptions options = new ShnoodiOptions();
		options.ReadOptions(this);

		mSurfaceViewAndRenderer = new ShnoodIGLES10SurfaceViewAndRenderer(this, (AudioManager)getSystemService(Context.AUDIO_SERVICE), options);
		setContentView(mSurfaceViewAndRenderer);
		mSurfaceViewAndRenderer.requestFocus();
		mSurfaceViewAndRenderer.setFocusableInTouchMode(true);

//		mSavedInstanceState = savedInstanceState;

	}

	@Override
	protected void onPause() {
		super.onPause();
		mSurfaceViewAndRenderer.onPause();

		GoToInGameMenu();
//		mSavedInstanceState.putSerializable("laststate", this.mGLSurfaceView.mRenderer.game);
//		onSaveInstanceState(mSavedInstanceState);
	}

	protected void onResume() {
		super.onResume();
		mSurfaceViewAndRenderer.onResume();
		
//		if(mSavedInstanceState != null && !mSavedInstanceState.isEmpty()) {
//			ShnoodIGame restoredGame = (ShnoodIGame)mSavedInstanceState.getSerializable("laststate");
//			this.mGLSurfaceView.mRenderer.game = restoredGame;
//		}
	}

	@Override
	public void onBackPressed() {

		OnClickListener2 dialogClickListener = new OnClickListener2(this);

		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setMessage("Are you sure you want to end the game?").setPositiveButton("Yes", dialogClickListener).setNegativeButton("No", dialogClickListener).show();

	}

	
	private void SetFullScreenMode() {
		this.requestWindowFeature(Window.FEATURE_NO_TITLE);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
	}

	private void SetWindowMode() {
		this.requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN, WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
	}


	private void GoToInGameMenu() {
		Intent InGameMenuIntent = new Intent(ShnoodIGLES10Activity.this,shnoodI.Presentation.ShnoodIMenuActivity.class);
		InGameMenuIntent.putExtra("isInGameMenu", true);
		InGameMenuIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
		startActivity(InGameMenuIntent);

	}



}

class OnClickListener2 implements DialogInterface.OnClickListener
{
	Activity mActivity;

	public OnClickListener2(Activity activity) {
		mActivity = activity;
	}


	public void onClick(DialogInterface dialog, int which) {
		switch (which){
		case DialogInterface.BUTTON_POSITIVE:
			//Yes button clicked

			dialog.dismiss();
			mActivity.finish();

			break;

		case DialogInterface.BUTTON_NEGATIVE:
			//No button clicked

			dialog.dismiss();

			break;
		}
	}

}




//@Override
//public void onSaveInstanceState(Bundle savedInstanceState) {
//  super.onSaveInstanceState(savedInstanceState);
//  // Save UI state changes to the savedInstanceState.
//  // This bundle will be passed to onCreate if the process is
//  // killed and restarted.
//  savedInstanceState.putBoolean("MyBoolean", true);
//  savedInstanceState.putDouble("myDouble", 1.9);
//  savedInstanceState.putInt("MyInt", 1);
//  savedInstanceState.putString("MyString", "Welcome back to Android");
//  // etc.
//}
//
//@Override
//public void onRestoreInstanceState(Bundle savedInstanceState) {
//  super.onRestoreInstanceState(savedInstanceState);
//  // Restore UI state from the savedInstanceState.
//  // This bundle has also been passed to onCreate.
//  boolean myBoolean = savedInstanceState.getBoolean("MyBoolean");
//  double myDouble = savedInstanceState.getDouble("myDouble");
//  int myInt = savedInstanceState.getInt("MyInt");
//  String myString = savedInstanceState.getString("MyString");
//}

