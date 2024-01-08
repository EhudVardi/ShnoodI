package shnoodI.PresentationLogic.UIElements;

import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.Color;
import android.util.Log;
import android.view.MotionEvent;

import shnoodI.Common.Geometry.vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;


public class GameControllerButtonRectangleTouchBoard extends GameControllerButtonRectangle{

	
	public Vector<Pointer> touchPointers;

	public GameControllerButtonRectangleTouchBoard(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, vector2d Size)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Size);

		
		touchPointers = new Vector<Pointer>();
		
		for (int i = 0; i < 10; i++) {
			touchPointers.add(new Pointer());
		}
		
		resetAllPointers();
		
	}



	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { 

		//draw nothing for now
		
		//draw all pointers
//		for (int i = 0; i < touchPointers.size(); i++) {
//			vector2d pointer = touchPointers.get(i);
//			
//			if (!isPointerReset(pointer))
//			{
//				GLESHandler.drawGLESCircle_UsingQuadTex(gl, pointer, 30, Color.WHITE, GLESHandler.texIDCirclePlane);
//				GLESHandler.drawGLESText(gl, (int)pointer.X, (int)pointer.Y, String.valueOf(i), 1f, Color.BLACK);
//				//GLESHandler.drawGLESQuad(gl, (float)pointer.X, (float)pointer.Y, this.Radious * 2, this.Radious * 2, this.Direction, this.getCurrentButtonColor(), this.Texture);
//			}
//			
//			GLESHandler.drawGLESLine_UsingQuadTex(gl, pointer, touchPointers.get((i + 1) % touchPointers.size()), 5, Color.BLACK);
//		}
		
		
		//draw pointer with depth
		for (int i = 0; i < touchPointers.size(); i++) {
			Pointer pointer = touchPointers.get(i);
		
		if (!pointer.isReset())
		{
			GLESHandler.drawGLESCircle_UsingQuadTex(gl, pointer.getPosition(), pointer.getPressure() * 750f, Color.WHITE, GLESHandler.texIDCirclePlane);
			
			GLESHandler.drawGLESText(gl, (int)pointer.getPosition().X, (int)pointer.getPosition().Y, String.valueOf(i), 1f, Color.BLACK);
			//GLESHandler.drawGLESText(gl, (int)pointer.getPosition().X, (int)pointer.getPosition().Y, String.valueOf(pointer.pressure), 1f, Color.BLACK);
			
			//GLESHandler.drawGLESQuad(gl, (float)pointer.X, (float)pointer.Y, this.Radious * 2, this.Radious * 2, this.Direction, this.getCurrentButtonColor(), this.Texture);
		}
		
		//GLESHandler.drawGLESLine_UsingQuadTex(gl, pointer, touchPointers.get((i + 1) % touchPointers.size()), 5, Color.BLACK);
	}
		
		
	}


	@Override
	public synchronized vector2d touchInput(MotionEvent e, vector2d surfaceSize) {

		this.lastTouchPoint.Set(e.getX(), surfaceSize.Y - e.getY());
		
		vector2d isPointInControllerRange = isPointIncontrollerRange(this.lastTouchPoint);
		 
		if (isPointInControllerRange != null)
		{
			final int pointerCount = e.getPointerCount();
		    
			if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE)
			{
				
				for (int i = 0; i < pointerCount; i++) {
					touchPointers.get(e.getPointerId(i)).setPointerPosition(this.lastTouchPoint);
					touchPointers.get(e.getPointerId(i)).setPointerPressure(e.getPressure(e.getPointerId(i)));
			    }
			}
			else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL)
			{
				for (int i = 0; i < pointerCount; i++) {
					touchPointers.get(e.getPointerId(i)).reset();
			    }
			}
		}
		else
		{
			resetAllPointers();
		}

		
		return super.touchInput(e, surfaceSize);
	}
	
	
//	 void printSamples(MotionEvent ev) {
//	     final int historySize = ev.getHistorySize();
//	     final int pointerCount = ev.getPointerCount();
//	     for (int h = 0; h < historySize; h++) {
//	    	 Log.v("", String.format("At time %d:", ev.getHistoricalEventTime(h)));
//	         for (int p = 0; p < pointerCount; p++) {
//	        	 Log.v("", String.format("  pointer %d: (%f,%f)", ev.getPointerId(p), ev.getHistoricalX(p, h), ev.getHistoricalY(p, h)));
//	         }
//	     }
//	     Log.v("", String.format("At time %d:", ev.getEventTime()));
//	     for (int p = 0; p < pointerCount; p++) {
//	    	 Log.v("", String.format("  pointer %d: (%f,%f)", ev.getPointerId(p), ev.getX(p), ev.getY(p)));
//	     }
//	 }

	private void resetAllPointers() {
		for (int i = 0; i < touchPointers.size(); i++) {
			touchPointers.get(i).reset();
		}
	}
	
	
	
	
	
	public class Pointer
	{
		vector2d positon;
		float pressure;
		
		public Pointer()
		{
			positon = new vector2d();
			reset();
		}
		
		
		public void reset() {
			positon.Set(-1, -1);
			pressure = 0;
		}

		public void setPointerPosition(vector2d newPosition) {
			positon.Set(newPosition.X, newPosition.Y);
		}

		public vector2d getPosition() {
			return positon;
		}

		public void setPointerPressure(float newPressure) {
			pressure = newPressure;
		}

		public float getPressure() {
			return pressure;
		}

		public boolean isReset() {
			return positon.X == -1 && positon.Y == -1;
		}
	}

}



