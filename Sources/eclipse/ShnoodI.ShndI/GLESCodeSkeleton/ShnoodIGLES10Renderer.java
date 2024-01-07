package GLESCodeSkeleton;
//package shnoodI.ShndI;
//
//
//import java.nio.*;
//
//import javax.microedition.khronos.egl.EGLConfig;
//import javax.microedition.khronos.opengles.GL10;
//
//import android.graphics.PointF;
//import android.opengl.GLSurfaceView;
//import android.opengl.GLU;
//
//public class ShnoodIGLES10Renderer implements GLSurfaceView.Renderer {
//
//	 private Circle circle;   // the triangle to be drawn
//	 	 
//	 	    /** Constructor */
//	 	    public ShnoodIGLES10Renderer() {
//	 	        this.circle = new Circle(new PointF(0,0), 0.5f, 360 );
//	 	    }
//	 	 
//	 	    @Override
//	 	    public void onDrawFrame(GL10 gl) {
//	 	        // clear Screen and Depth Buffer
//	 	        gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
//	 	 
//	 	        // Reset the Modelview Matrix
//	 	        gl.glLoadIdentity();
//	 	 
//	 	        // Drawing
//	 	        gl.glTranslatef(0.0f, 0.0f, -5.0f);     // move 5 units INTO the screen
//	 	                                                // is the same as moving the camera 5 units away
//	 	       circle.draw(gl);                      // Draw the triangle
//	 	 
//	 	    }
//	 	 
//	 	    @Override
//	 	    public void onSurfaceChanged(GL10 gl, int width, int height) {
//	 	        if(height == 0) {                       //Prevent A Divide By Zero By
//	             height = 1;                         //Making Height Equal One
//	         }
//	 	 
//	 	        gl.glViewport(0, 0, width, height);     //Reset The Current Viewport
//	 	        gl.glMatrixMode(GL10.GL_PROJECTION);    //Select The Projection Matrix
//	 	        gl.glLoadIdentity();                    //Reset The Projection Matrix
//	 	 
//	 	        //Calculate The Aspect Ratio Of The Window
//	 	        GLU.gluPerspective(gl, 45.0f, (float)width / (float)height, 0.1f, 100.0f);
//	 	 
//	 	        gl.glMatrixMode(GL10.GL_MODELVIEW);     //Select The Modelview Matrix
//	 	        gl.glLoadIdentity();                    //Reset The Modelview Matrix
//	 	    }
//	 	 
//	 	    @Override
//	 	    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
//	 	    }
//	 	    
//	 	    
////	private FloatBuffer triangleVB;
////
////	private void initShapes(){
////
////		float triangleCoords[] = {
////				// X, Y, Z
////				-0.5f, -0.25f, 0,
////				0.5f, -0.25f, 0,
////				0.0f,  0.559016994f, 0
////		}; 
////
////		// initialize vertex Buffer for triangle  
////		ByteBuffer vbb = ByteBuffer.allocateDirect(
////				// (# of coordinate values * 4 bytes per float)
////				triangleCoords.length * 4); 
////		vbb.order(ByteOrder.nativeOrder());// use the device hardware's native byte order
////		triangleVB = vbb.asFloatBuffer();  // create a floating point buffer from the ByteBuffer
////		triangleVB.put(triangleCoords);    // add the coordinates to the FloatBuffer
////		triangleVB.position(0);            // set the buffer to read the first coordinate
////
////	}
////
////	public void onSurfaceCreated(GL10 gl, EGLConfig config) 
////	{
////
////		// Set the background frame color
////		gl.glClearColor(0.5f, 0.5f, 0.5f, 1.0f);
////
////		// initialize the triangle vertex array
////		initShapes();
////
////
////
////	}
////
////	public void onDrawFrame(GL10 gl) 
////	{
////		gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
////
////		// set the colour for the triangle
////		gl.glColor4f(0.0f, 1.0f, 0.0f, 0.5f);
////
////		// Point to our vertex buffer
////		gl.glVertexPointer(3, GL10.GL_FLOAT, 0, vertexBuffer);
////
////		// Draw the vertices as triangle strip
////		gl.glDrawArrays(GL10.GL_TRIANGLE_STRIP, 0, vertices.length / 3);
////
////		//Disable the client state before leaving
////		gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
////		// Redraw background color
////		gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);
////
////		// Draw the triangle
////		gl.glColor4f(0.63671875f, 0.76953125f, 0.22265625f, 0.0f);
////		gl.glVertexPointer(3, GL10.GL_FLOAT, 0, triangleVB);
////		gl.glDrawArrays(GL10.GL_TRIANGLES, 0, 3);
////	}
////
////	public void onSurfaceChanged(GL10 gl, int width, int height)
////	{
////		gl.glViewport(0, 0, width, height);
////
////		// Enable use of vertex arrays
////		gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
////	}
//
//
//
//}
