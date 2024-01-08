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

	public GameControllerButtonRectangleTouchBoard(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, float Radious, vector2d Size)
	{
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious, Size);

		
		touchPointers = new Vector<vector2d>();
		
		for (int i = 0; i < 10; i++) {
			touchPointers.add(new vector2d());
		}
		
		resetAllPointers();
		
	}



	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) { 

		//draw nothing for now
		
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
					setPointer(touchPointers.get(e.getPointerId(i)), this.lastTouchPoint);
			    }
			}
			else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL)
			{
				for (int i = 0; i < pointerCount; i++) {
					resetPointer(touchPointers.get(e.getPointerId(i)));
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
			resetPointer(touchPointers.get(i));
		}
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
