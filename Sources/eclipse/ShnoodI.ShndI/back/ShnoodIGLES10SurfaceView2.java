
//package back;
//
//import javax.microedition.khronos.egl.EGLConfig;
//import javax.microedition.khronos.opengles.GL10;
//
//import shnoodI.Logic.*;
//
//import android.content.Context;
//import android.opengl.GLSurfaceView;
//
//public class ShnoodIGLES10SurfaceView2 extends GLSurfaceView{
//
//	private ShnoodIGLES10Renderer2 mRenderer;
//	public Context mContext;
//	
//	public ShnoodIGame game;
//
//    public ShnoodIGLES10SurfaceView2(Context context) 
//    {
//        super(context);
//        mContext = context;
//        //mRenderer = new ShnoodIGLES10Renderer2(mContext);
//        mRenderer = new ShnoodIGLES10Renderer2(mContext, getWidth(), getHeight());
//        setRenderer(mRenderer);
//        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
//        
//    }
//
//
//    public void onSurfaceChanged(GL10 gl, int width, int height) 
//    {
//    	gl.glViewport(0, 0, width, height);
//
//        float ratio = (float) width / height;
//        gl.glMatrixMode(GL10.GL_PROJECTION);
//        gl.glLoadIdentity();
//        gl.glFrustumf(-ratio, ratio, -1, 1, 1, 10);
//
//        mRenderer.ResizeBoxSize(width, height);
//    }
//
//        
//    public void onSurfaceCreated(GL10 gl, EGLConfig config) 
//    {
//    
//    	gl.glDisable(GL10.GL_DITHER);
//    	gl.glHint(GL10.GL_PERSPECTIVE_CORRECTION_HINT, GL10.GL_FASTEST);
//
//    	gl.glClearColor(1,1,1,1);
//        gl.glEnable(GL10.GL_CULL_FACE);
//        gl.glShadeModel(GL10.GL_SMOOTH);
//        gl.glEnable(GL10.GL_DEPTH_TEST);
//    }
//
//
////    @Override
////    protected void onDraw(Canvas canvas) {
////    	// TODO Auto-generated method stub
////    	super.onDraw(canvas);
////    	
////    	
////    	
////    }
//    
//    
//    
//
//    
//    
//}