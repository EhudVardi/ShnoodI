package shnoodI.Interfaces;

import shnoodI.Common.vector2d;
import android.view.MotionEvent;

public interface ITouchInput {

	public abstract vector2d touchInput(MotionEvent e, vector2d alignedTouchPosition);
	
	
}