package shnoodI.PresentationLogic.UIElements;

import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.Color;
import android.util.Log;
import android.view.MotionEvent;

import shnoodI.Common.Geometry.Vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;


public class GameControllerButtonRectangleTouchBoard extends GameControllerButtonRectangle{

	
	public PointerSet pointers;
	
	
	public GameControllerButtonRectangleTouchBoard(GameController parentController, Texture Texture, Vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, Vector2d Size)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Size);

		pointers = new PointerSet(10);
		
	}





	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { 

		/* DO NOT DRAW TOUCH BOARD (not nice :) */
		/*
		//draw pointers
		for (int i = 0; i < pointers.size(); i++) {
			Pointer pointer = pointers.getAt(i);
			
			if (!pointer.isReset())
			{
				GLESHandler.drawGLESCircle_UsingQuadTex(gl, pointer.getLocation(), pointer.getPressure() * 400, Color.WHITE, GLESHandler.texIDCirclePlane);
				GLESHandler.drawGLESText(gl, (int)pointer.getLocation().X, (int)pointer.getLocation().Y, String.valueOf(i), 1f, Color.BLACK);
				//GLESHandler.drawGLESQuad(gl, (float)pointer.X, (float)pointer.Y, this.Radious * 2, this.Radious * 2, this.Direction, this.getCurrentButtonColor(), this.Texture);
			}
			
			GLESHandler.drawGLESLine_UsingQuadTex(gl, pointer.getLocation(), pointers.getAt((i + 1) % pointers.size()).getLocation(), 5, Color.BLACK);
		}
		*/
	}


	
	

	@Override
	public synchronized Vector2d touchInput(MotionEvent ev, Vector2d surfaceSize) {
	    final int action = ev.getAction();
	    switch (action & MotionEvent.ACTION_MASK) {
	    case MotionEvent.ACTION_DOWN: { //first pointer has risen
	        
	    	float x = ev.getX();
	        float y = (float)surfaceSize.Y - ev.getY();
	        float pressure = ev.getPressure();
	        
	        pointers.setAt(0, x, y, pressure);
	        break;
	    }
	        
	    case MotionEvent.ACTION_POINTER_DOWN: { //second+ pointer has risen
	        //Extract the index of the pointer that risen in the touch sensor
	        final int pointerIndex = (action & MotionEvent.ACTION_POINTER_INDEX_MASK) 
	        						 >> MotionEvent.ACTION_POINTER_INDEX_SHIFT;
	        //final int pointerId = ev.getPointerId(pointerIndex);
	        
	        float x = ev.getX(pointerIndex);
	        float y = (float)surfaceSize.Y - ev.getY(pointerIndex);
	        float pressure = ev.getPressure(pointerIndex);
	        
	        pointers.setAt(pointerIndex, x, y, pressure);

	        break;
	    }
	        
	    case MotionEvent.ACTION_MOVE: { //any pointer has moved
	        // Find the index of the active pointer and fetch its position
	        
	    	for (int i = 0; i < pointers.size(); i++) {
	    		if (i < ev.getPointerCount())
	    		{
		    		final float x = ev.getX(i);
			        final float y = (float)surfaceSize.Y - ev.getY(i);
			        float pressure = ev.getPressure(i);
			        
			        pointers.setAt(i, x, y, pressure);
	    		}
	    		else
	    		{
	    			
	    		}
		    }
	        
	        break;
	    }
	        
	    case MotionEvent.ACTION_UP: { //first pointer has left
	    	pointers.resetAllPointers();
	        break;
	    }
	        
	    case MotionEvent.ACTION_POINTER_UP: { //second+ pointer has left
	        // Extract the index of the pointer that left the touch sensor
	        final int pointerIndex = (action & MotionEvent.ACTION_POINTER_INDEX_MASK) 
	        						 >> MotionEvent.ACTION_POINTER_INDEX_SHIFT;
	        //final int pointerId = ev.getPointerId(pointerIndex);
	        
	        pointers.getAt(pointerIndex).reset();
	        
            
	        break;
	    }
	    
	    case MotionEvent.ACTION_CANCEL: {
	    	pointers.resetAllPointers();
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


	public class PointerSet
	{
		Vector<Pointer> pointers;
		
		public PointerSet(int pointerCount)
		{
			pointers = new Vector<Pointer>();
			
			for (int i = 0; i < pointerCount; i++) {
				pointers.add(new Pointer());
			}
			
			resetAllPointers();
		}
		
		public Pointer getAt(int index)
		{
			return pointers.get(index);
		}
		
		public void setAt(int index, float x, float y, float pressure)
		{
			pointers.get(index).setLocation(x, y);
			pointers.get(index).setPressure(pressure);
		}
		
		public void resetAt(int index)
		{
			pointers.get(index).reset();
		}
		
		private void resetAllPointers() {
			for (int i = 0; i < pointers.size(); i++) {
				resetAt(i);
			}
		}
		
		public int size()
		{
			return pointers.size();
		}
		
		public int countActivePointers()
		{
			int count = 0;
			for (int i = 0; i < pointers.size(); i++) {
				if (!pointers.get(i).isReset())
					count++;
			}
			return count;
		}
	}
	
	public class Pointer
	{
		Vector2d location;
		float pressure;
		
		public Pointer()
		{
			location = new Vector2d();
			reset();
		}
		
		public void setLocation(float x, float y) {
			this.location.Set(x, y);
		}

		public void setPressure(float pressure) {
			this.pressure = pressure;
		}

		public Vector2d getLocation() {
			return this.location;
		}

		public float getPressure() {
			return this.pressure;
		}

		public void reset() {
			setLocation(-1,-1);
			setPressure(0);
		}
		
		public Boolean isReset() {
			return location.X == -1f && location.Y == -1f && pressure == 0f;
		}
		
		

		
	}
}