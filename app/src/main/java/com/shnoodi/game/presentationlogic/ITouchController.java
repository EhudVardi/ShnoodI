package com.shnoodi.game.presentationlogic;

import android.view.MotionEvent;
import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.logic.ShnoodIGame;

public interface ITouchController {
    void controllerTouchInput(MotionEvent e, Vector2d surfaceSize, ShnoodIGame game);
}
