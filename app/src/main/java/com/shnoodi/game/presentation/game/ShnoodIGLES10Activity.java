package com.shnoodi.game.presentation.game;

import java.io.File;
import java.io.IOException;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;
import org.simpleframework.xml.Serializer;
import org.simpleframework.xml.core.Persister;

import com.shnoodi.game.common.ShnoodIOptions;
import com.shnoodi.game.presentation.ShnoodIActivity;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.media.AudioManager;
import android.os.Bundle;

public class ShnoodIGLES10Activity extends ShnoodIActivity {
	private ShnoodIGLES10SurfaceViewAndRenderer mSurfaceViewAndRenderer;
	// private Bundle mSavedInstanceState;

	ShnoodIOptions options;

	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		// SetFullScreenMode();

		// new Example().doSerializeExample();
		
		options = new ShnoodIOptions(this);
		options.ReadOptions();

		mSurfaceViewAndRenderer = new ShnoodIGLES10SurfaceViewAndRenderer(this,
				(AudioManager) getSystemService(Context.AUDIO_SERVICE), options);
		setContentView(mSurfaceViewAndRenderer);
		mSurfaceViewAndRenderer.requestFocus();
		mSurfaceViewAndRenderer.setFocusableInTouchMode(true);

		// mSavedInstanceState = savedInstanceState;

	}

	@Override
	protected void onPause() {
		super.onPause();
		mSurfaceViewAndRenderer.onPause();

		// GoToInGameMenu();

		// mSavedInstanceState.putSerializable("laststate",
		// this.mGLSurfaceView.mRenderer.game);
		// onSaveInstanceState(mSavedInstanceState);
	}

	protected void onResume() {
		super.onResume();
		mSurfaceViewAndRenderer.onResume();

		// if(mSavedInstanceState != null && !mSavedInstanceState.isEmpty()) {
		// ShnoodIGame restoredGame =
		// (ShnoodIGame)mSavedInstanceState.getSerializable("laststate");
		// this.mGLSurfaceView.mRenderer.game = restoredGame;
		// }
	}

	@Override
	public void onBackPressed() {

		OnClickListener2 dialogClickListener = new OnClickListener2(this);

		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setMessage("Are you sure you want to exit?")
				.setPositiveButton("Yes", dialogClickListener)
				.setNegativeButton("No", dialogClickListener).show();

	}

	// private void GoToInGameMenu() {
	// Intent InGameMenuIntent = new
	// Intent(ShnoodIGLES10Activity.this,com.shnoodi.game.presentation.ShnoodIMenuActivity.class);
	// InGameMenuIntent.putExtra("isInGameMenu", true);
	// InGameMenuIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
	// startActivity(InGameMenuIntent);
	// }

}

class OnClickListener2 implements DialogInterface.OnClickListener {
	Activity mActivity;

	public OnClickListener2(Activity activity) {
		mActivity = activity;
	}

	public void onClick(DialogInterface dialog, int which) {
		switch (which) {
		case DialogInterface.BUTTON_POSITIVE:
			// Yes button clicked

			dialog.dismiss();
			mActivity.finish();

			break;

		case DialogInterface.BUTTON_NEGATIVE:
			// No button clicked

			dialog.dismiss();

			break;
		}
	}

}

// @Override
// public void onSaveInstanceState(Bundle savedInstanceState) {
// super.onSaveInstanceState(savedInstanceState);
// // Save UI state changes to the savedInstanceState.
// // This bundle will be passed to onCreate if the process is
// // killed and restarted.
// savedInstanceState.putBoolean("MyBoolean", true);
// savedInstanceState.putDouble("myDouble", 1.9);
// savedInstanceState.putInt("MyInt", 1);
// savedInstanceState.putString("MyString", "Welcome back to Android");
// // etc.
// }
//
// @Override
// public void onRestoreInstanceState(Bundle savedInstanceState) {
// super.onRestoreInstanceState(savedInstanceState);
// // Restore UI state from the savedInstanceState.
// // This bundle has also been passed to onCreate.
// boolean myBoolean = savedInstanceState.getBoolean("MyBoolean");
// double myDouble = savedInstanceState.getDouble("myDouble");
// int myInt = savedInstanceState.getInt("MyInt");
// String myString = savedInstanceState.getString("MyString");
// }

@Root
class Example {

	@Element
	private String text;

	@Element
	private int index;

	public Example() {
		super();
	}

	public Example(String text, int index) {
		this.text = text;
		this.index = index;
	}

	public String getMessage() {
		return text;
	}

	public int getId() {
		return index;
	}

	//
	public void doSerializeExample() {
		Serializer serializer = new Persister();
		Example example = new Example("Example message", 123);
		// File result = new File(Environment.getExternalStorageDirectory() +
		// File.separator + "example.xml");
		File result = new File("example.xml");

		if (!result.exists()) {
			try {
				result.createNewFile();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		try {
			serializer.write(example, result);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		Serializer serializer2 = new Persister();
		File result2 = new File("example.xml");
		Example example2 = null;

		try {
			example2 = serializer2.read(Example.class, result2);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
	}
	//

}
