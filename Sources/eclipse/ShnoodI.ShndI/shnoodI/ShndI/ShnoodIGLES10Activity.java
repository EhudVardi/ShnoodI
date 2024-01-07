package shnoodI.ShndI;

import shnoodI.Common.vector2d;
import android.app.Activity;
import android.content.Context;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.MotionEvent;

public class ShnoodIGLES10Activity extends Activity {
  
    private ShnoodIGL10GameViewRenderer mGLView;
  
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Create a GLSurfaceView instance and set it
        // as the ContentView for this Activity.
        //mGLView = new ShnoodIGLES10SurfaceView(this);
        mGLView = new ShnoodIGL10GameViewRenderer(this);
       setContentView(mGLView);
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // The following call pauses the rendering thread.
        // If your OpenGL application is memory intensive,
        // you should consider de-allocating objects that
        // consume significant memory here.
        mGLView.onPause();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // The following call resumes a paused rendering thread.
        // If you de-allocated graphic objects for onPause()
        // this is a good place to re-allocate them.
        mGLView.onResume();
    }
    
    
    @Override public boolean onTrackballEvent(MotionEvent e) {
    	
        return true;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
    	
    	
        float x = e.getX();
        float y = e.getY();
        
        
//        mGLView.game.bd.get(0).Location.X = mGLView.getWidth()  - x;
//    	  mGLView.game.bd.get(0).Location.Y = mGLView.getHeight() -  y;
        
        switch (e.getAction()) {
        
        case MotionEvent.ACTION_MOVE:
//        	if (mGLView.game.pick != null)
//        		mGLView.game.release = new vector2d(e.getX(), e.getX());
        	break;
        	
        case MotionEvent.ACTION_DOWN:
        	mGLView.game.pick = new vector2d(e.getX(), e.getY());
        	break;
        	
        case MotionEvent.ACTION_UP:
        	
        	//if (mGLView.game.pick != null)
        		mGLView.game.release = new vector2d(e.getX(), e.getX());
        	mGLView.game.FireCue();
        	break;
        	
        }
        return true;
    }

}
  
//class ShnoodIGLES10SurfaceView extends GLSurfaceView {
//
//    public ShnoodIGLES10SurfaceView(Context context){
//        super(context);
//        
//        // Set the Renderer for drawing on the GLSurfaceView
//        setRenderer(new ShnoodIGLES10Renderer());
//    }
//}