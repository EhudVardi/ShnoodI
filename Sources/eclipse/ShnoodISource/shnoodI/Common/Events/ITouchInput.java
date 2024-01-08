package shnoodI.Common.Events;

import shnoodI.Common.Geometry.Vector2d;
import android.view.MotionEvent;

public interface ITouchInput {

	public abstract Vector2d touchInput(MotionEvent e, Vector2d alignedTouchPosition);
	
	
}