
//package back;
//
//import back.ShnoodIGL10GameViewRenderer;
//import shnoodI.Common.vector2d;
//import android.app.Activity;
//import android.content.Context;
//import android.opengl.GLSurfaceView;
//import android.os.Bundle;
//import android.view.MotionEvent;
//import android.view.Window;
//import android.view.WindowManager;
//
//public class ShnoodIGLES10Activity extends Activity {
//
//	private ShnoodIGL10GameViewRenderer mGLView;
//
//	@Override
//	public void onCreate(Bundle savedInstanceState) {
//		super.onCreate(savedInstanceState);
//
//
//		// Set fullscreen
//		this.requestWindowFeature(Window.FEATURE_NO_TITLE); // (NEW)
//		getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN); // (NEW)
//
//
//		// Create a GLSurfaceView instance and set it
//		// as the ContentView for this Activity.
//		//mGLView = new ShnoodIGLES10SurfaceView(this);
//		mGLView = new ShnoodIGL10GameViewRenderer(this);
//		setContentView(mGLView);
//	}
//
//	@Override
//	protected void onPause() {
//		super.onPause();
//		// The following call pauses the rendering thread.
//		// If your OpenGL application is memory intensive,
//		// you should consider de-allocating objects that
//		// consume significant memory here.
//		mGLView.onPause();
//	}
//
//	@Override
//	protected void onResume() {
//		super.onResume();
//		// The following call resumes a paused rendering thread.
//		// If you de-allocated graphic objects for onPause()
//		// this is a good place to re-allocate them.
//		mGLView.onResume();
//	}
//
//
//	@Override public boolean onTrackballEvent(MotionEvent e) {
//
//		return true;
//	}
//
//	@Override public boolean onTouchEvent(MotionEvent e) {
//
//		//pick-move-release touch selector
//		switch (e.getAction()) {
//
//		case MotionEvent.ACTION_DOWN:
//			
//			mGLView.game.pick.X = mGLView.game.bd.get(0).Location.X;
//			mGLView.game.pick.Y = mGLView.game.bd.get(0).Location.Y;
//			
//			mGLView.game.release.X = e.getX();
//			mGLView.game.release.Y = e.getY();
//
//			
//			break;
//
//		case MotionEvent.ACTION_MOVE:
//			break;
//
//		case MotionEvent.ACTION_UP:
//			//mGLView.game.FireCue();
//			break;
//
//		}
//		
//		//pick-move-release touch selector
////		switch (e.getAction()) {
////
////		case MotionEvent.ACTION_DOWN:
////			//mGLView.game.pick = new vector2d(-e.getX(), e.getY());
////			mGLView.game.pick.X = -e.getX();
////			mGLView.game.pick.Y = e.getY();
////			mGLView.game.release.X = -e.getX();
////			mGLView.game.release.Y = e.getY();
////
////			break;
////
////		case MotionEvent.ACTION_MOVE:
////			//mGLView.game.release = new vector2d(-e.getX(), e.getY());
////			mGLView.game.release.X = -e.getX();
////			mGLView.game.release.Y = e.getY();
////			break;
////
////		case MotionEvent.ACTION_UP:
////			mGLView.game.release = new vector2d(-e.getX(), e.getY());
////			mGLView.game.FireCue();
////			break;
////
////		}
//		return true;
//	}
//
//}
//
////class ShnoodIGLES10SurfaceView extends GLSurfaceView {
////
////    public ShnoodIGLES10SurfaceView(Context context){
////        super(context);
////        
////        // Set the Renderer for drawing on the GLSurfaceView
////        setRenderer(new ShnoodIGLES10Renderer());
////    }
////}