
//package GLESCodeSkeleton;
//
//import javax.microedition.khronos.egl.EGLConfig;
//import javax.microedition.khronos.opengles.GL10;
//
//import android.content.Context;
//import android.opengl.GLES20;
//import android.opengl.GLSurfaceView;
//import android.opengl.GLU;
//import android.opengl.Matrix;
//
//public class ShnoodIGLES20SurfaceView extends GLSurfaceView {
//
//	private int muMVPMatrixHandle;
//    private float[] mMVPMatrix = new float[16];
//    private float[] mMMatrix = new float[16];
//    private float[] mVMatrix = new float[16];
//    private float[] mProjMatrix = new float[16];
//	private int mProgram;
//
//	public ShnoodIGLES20SurfaceView(Context context){
//		super(context);
//		// Create an OpenGL ES 2.0 context.
//        setEGLContextClientVersion(2);
//        // Set the Renderer for drawing on the GLSurfaceView
//        setRenderer(new ShnoodIGLES20Renderer());
//
//	}
//	
//	public void onSurfaceChanged(GL10 unused, int width, int height) {
//        GLES20.glViewport(0, 0, width, height);
//        
//        float ratio = (float) width / height;
//        
//        // this projection matrix is applied to object coodinates
//        // in the onDrawFrame() method
//        Matrix.frustumM(mProjMatrix, 0, -ratio, ratio, -1, 1, 3, 7);
//        
//        muMVPMatrixHandle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix");
//        // Create a camera view matrix
//        Matrix.setLookAtM(mVMatrix, 0, 0, 0, -3, 0f, 0f, 0f, 0f, 1.0f, 0.0f);
//}  
//
//	public void onDrawFrame(GL10 gl) {
//        
//        // Set GL_MODELVIEW transformation mode
//        gl.glMatrixMode(GL10.GL_MODELVIEW);
//        gl.glLoadIdentity();                      // reset the matrix to its default state
//
//        // When using GL_MODELVIEW, you must set the camera view
//        GLU.gluLookAt(gl, 0, 0, -5, 0f, 0f, 0f, 0f, 1.0f, 0.0f);
//        
//     // Combine the projection and camera view matrices
//        Matrix.multiplyMM(mMVPMatrix, 0, mProjMatrix, 0, mVMatrix, 0);
//
//        // Apply the combined projection and camera view transformations
//        GLES20.glUniformMatrix4fv(muMVPMatrixHandle, 1, false, mMVPMatrix, 0);
//
//        // Draw objects
//
//        
//    }
//	
//	public void onSurfaceCreated(GL10 unused, EGLConfig config) {
//        
//        muMVPMatrixHandle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix");
//        // Create a camera view matrix
//        Matrix.setLookAtM(mVMatrix, 0, 0, 0, -3, 0f, 0f, 0f, 0f, 1.0f, 0.0f);
//
//    }
//	
//}
