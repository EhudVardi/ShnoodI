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

	
	
	
	public Vector<vector2d> touchPointers;

	public GameControllerButtonRectangleTouchBoard(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, vector2d Size)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Size);

		
		touchPointers = new Vector<vector2d>();
		
		for (int i = 0; i < 10; i++) {
			touchPointers.add(new vector2d());
		}
		
		resetAllPointers();
		
	}



	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { 

		//draw pointers
		for (int i = 0; i < touchPointers.size(); i++) {
			vector2d pointer = touchPointers.get(i);
			
			if (!isPointerReset(pointer))
			{
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, pointer, 30, Color.WHITE, GLESHandler.texIDCirclePlane);
				GLESHandler.drawGLESText(gl, (int)pointer.X, (int)pointer.Y, String.valueOf(i), 1f, Color.BLACK);
				//GLESHandler.drawGLESQuad(gl, (float)pointer.X, (float)pointer.Y, this.Radious * 2, this.Radious * 2, this.Direction, this.getCurrentButtonColor(), this.Texture);
			}
			
			GLESHandler.drawGLESLine_UsingQuadTex(gl, pointer, touchPointers.get((i + 1) % touchPointers.size()), 5, Color.BLACK);
		}
	}


	
	

	@Override
	public synchronized vector2d touchInput(MotionEvent ev, vector2d surfaceSize) {
	    final int action = ev.getAction();
	    switch (action & MotionEvent.ACTION_MASK) {
	    case MotionEvent.ACTION_DOWN: { //first pointer has risen
	        
	    	float x = ev.getX();
	        float y = ev.getY();
	        touchPointers.get(0).Set(x, surfaceSize.Y - y);
	        break;
	    }
	        
	    case MotionEvent.ACTION_POINTER_DOWN: { //second+ pointer has risen
	        //Extract the index of the pointer that risen in the touch sensor
	        final int pointerIndex = (action & MotionEvent.ACTION_POINTER_INDEX_MASK) 
	        						 >> MotionEvent.ACTION_POINTER_INDEX_SHIFT;
	        //final int pointerId = ev.getPointerId(pointerIndex);
	        
	        float x = ev.getX(pointerIndex);
	        float y = ev.getY(pointerIndex);
	        touchPointers.get(pointerIndex).Set(x, surfaceSize.Y - y);

	        break;
	    }
	        
	    case MotionEvent.ACTION_MOVE: { //any pointer has moved
	        // Find the index of the active pointer and fetch its position
	        
	    	for (int i = 0; i < touchPointers.size(); i++) {
	    		if (i < ev.getPointerCount())
	    		{
		    		final float x = ev.getX(i);
			        final float y = ev.getY(i);
			        touchPointers.get(i).Set(x, surfaceSize.Y - y);
	    		}
	    		else
	    		{
	    			
	    		}
		    }
	        
	        break;
	    }
	        
	    case MotionEvent.ACTION_UP: { //first pointer has left
	    	resetAllPointers();
	        break;
	    }
	        
	    case MotionEvent.ACTION_POINTER_UP: { //second+ pointer has left
	        // Extract the index of the pointer that left the touch sensor
	        final int pointerIndex = (action & MotionEvent.ACTION_POINTER_INDEX_MASK) 
	        						 >> MotionEvent.ACTION_POINTER_INDEX_SHIFT;
	        //final int pointerId = ev.getPointerId(pointerIndex);
	        
	        touchPointers.get(pointerIndex).Set(-1, -1);
            
	        break;
	    }
	    
	    case MotionEvent.ACTION_CANCEL: {
	    	resetAllPointers();
	        break;
	    }
	    
	    
	    }
	    
	    return super.touchInput(ev, surfaceSize);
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
			resetPointer(touchPointers.get(i));
		}
	}


	public int countActivePointers()
	{
		int count = 0;
		for (int i = 0; i < touchPointers.size(); i++) {
			if (!isPointerReset(touchPointers.get(i)))
				count++;
		}
		return count;
	}

	private void resetPointer(vector2d pointer) {
		pointer.Set(-1, -1);
	}

	private void setPointer(vector2d pointer, vector2d newValue) {
		pointer.Set(newValue.X, newValue.Y);
	}


	
	private boolean isPointerReset(vector2d pointer) {
		return pointer.X == -1 && pointer.Y == -1;
	}
}