package com.shnoodi.game.common.events;

import com.shnoodi.game.common.geometry.Vector2d;
import android.view.MotionEvent;

public interface ITouchInput {

	public abstract Vector2d touchInput(MotionEvent e,
			Vector2d alignedTouchPosition);

}