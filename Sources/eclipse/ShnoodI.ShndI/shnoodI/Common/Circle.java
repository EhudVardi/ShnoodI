package shnoodI.Common;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.PointF;

	public class Circle {

		private FloatBuffer vertexBuffer;   // buffer holding the vertices

		private float vertices[] = { };

		public Circle(float radious, int complexity)
		{
			
		}
		
		public Circle(PointF loc, float radious, int complexity) {
			//calc vertices of circle
			List<Float> verticesList = new Vector<Float>(); 
			
			//vertices = new float[(complexity + 1) * 3];
			
			verticesList.add(loc.x); 
			verticesList.add(loc.y); 
			//verticesList.add(0f);
			
            for (int i = 0; i < complexity + 1 ; i++)
            {
                double angle = (double)i / complexity * Math.PI * 2;
                
                verticesList.add(loc.x + (float)Math.sin(angle) * radious);
                verticesList.add(loc.y + (float)Math.cos(angle) * radious);
                //verticesList.add(0f);
            }
            
            vertices = new float[verticesList.size()];
            for (int i = 0; i < verticesList.size(); i++)
            {
            	vertices[i] = verticesList.get(i);
            }
            
            
			// a float has 4 bytes so we allocate for each coordinate 4 bytes
			ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
			vertexByteBuffer.order(ByteOrder.nativeOrder());

			// allocates the memory from the byte buffer
			vertexBuffer = vertexByteBuffer.asFloatBuffer();

			// fill the vertexBuffer with the vertices
			vertexBuffer.put(vertices);

			// set the cursor position to the beginning of the buffer
			vertexBuffer.position(0);
		}

		public void TransformByVector(PointF loc)
		{
			for (int i= 0; i < vertexBuffer.capacity() ; i++)
			{
				
			}
		}
		
		
		
		public void draw(GL10 gl) {
			gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);

			// set the colour for the triangle
			gl.glColor4f(0.0f, 1.0f, 0.0f, 0.5f);

			// Point to our vertex buffer
			gl.glVertexPointer(2, GL10.GL_FLOAT, 0, vertexBuffer);
			
			// Draw the vertices as triangle strip
			gl.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, vertices.length / 2);

			//Disable the client state before leaving
			gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
		}
	}
	
//	public class Triangle {
//
//		private FloatBuffer vertexBuffer;   // buffer holding the vertices
//
//		private float vertices[] = {
//				-0.5f, -0.5f,  0.0f,        // V1 - first vertex (x,y,z)
//				0.5f, -0.5f,  0.0f,        // V2 - second vertex
//				0.0f,  0.5f,  0.0f         // V3 - third vertex
//		};
//
//		public Triangle() {
//			// a float has 4 bytes so we allocate for each coordinate 4 bytes
//			ByteBuffer vertexByteBuffer = ByteBuffer.allocateDirect(vertices.length * 4);
//			vertexByteBuffer.order(ByteOrder.nativeOrder());
//
//			// allocates the memory from the byte buffer
//			vertexBuffer = vertexByteBuffer.asFloatBuffer();
//
//			// fill the vertexBuffer with the vertices
//			vertexBuffer.put(vertices);
//
//			// set the cursor position to the beginning of the buffer
//			vertexBuffer.position(0);
//		}
//
//		public void draw(GL10 gl) {
//			gl.glEnableClientState(GL10.GL_VERTEX_ARRAY);
//
//			// set the colour for the triangle
//			gl.glColor4f(0.0f, 1.0f, 0.0f, 0.5f);
//
//			// Point to our vertex buffer
//			gl.glVertexPointer(3, GL10.GL_FLOAT, 0, vertexBuffer);
//
//			// Draw the vertices as triangle strip
//			gl.glDrawArrays(GL10.GL_TRIANGLE_STRIP, 0, vertices.length / 3);
//
//			//Disable the client state before leaving
//			gl.glDisableClientState(GL10.GL_VERTEX_ARRAY);
//		}
//	}
