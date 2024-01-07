package shnoodI.Common;

import android.view.MotionEvent;

public interface ITouchInput {

	public abstract void touchInput(MotionEvent e, vector2d alignedTouchPosition);
	
	
}