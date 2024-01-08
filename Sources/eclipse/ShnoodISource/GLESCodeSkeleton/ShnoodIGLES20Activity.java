
//package GLESCodeSkeleton;
//
//import android.app.Activity;
//import android.app.ActivityManager;
//import android.content.Context;
//import android.content.pm.ConfigurationInfo;
//import android.opengl.GLSurfaceView;
//import android.os.Bundle;
//
//public class ShnoodIGLES20Activity extends Activity {
//	
//	/////NOTE: apparently, the emulator doesn't support OpenGL ES 2.0
//	private GLSurfaceView mGLSurfaceView;
//
//	
//    /** A Starting Point */
//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        
//        mGLSurfaceView = new ShnoodIGLES20SurfaceView(this);
////        if (detectOpenGLES20()) {
////            // Tell the surface view we want to create an OpenGL ES 2.0-compatible
////            // context, and set an OpenGL ES 2.0-compatible renderer.
////            mGLSurfaceView.setEGLContextClientVersion(2);
////            mGLSurfaceView.setRenderer(new GLES20TriangleRenderer(this));
////        } else {
////            // Set an OpenGL ES 1.x-compatible renderer. In a real application
////            // this renderer might approximate the same output as the 2.0 renderer.
//            //mGLSurfaceView.setRenderer(new ShnoodIGLES20Renderer(this));
////        }
//        
//        setContentView(mGLSurfaceView);
//    }
//    
//    private boolean detectOpenGLES20() {
//        ActivityManager am =
//            (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
//        ConfigurationInfo info = am.getDeviceConfigurationInfo();
//        return (info.reqGlEsVersion >= 0x20000);
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        // The following call pauses the rendering thread.
//        // If your OpenGL application is memory intensive,
//        // you should consider de-allocating objects that
//        // consume significant memory here.
//        mGLSurfaceView.onPause();
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        // The following call resumes a paused rendering thread.
//        // If you de-allocated graphic objects for onPause()
//        // this is a good place to re-allocate them.
//        mGLSurfaceView.onResume();
//    }
//
//}