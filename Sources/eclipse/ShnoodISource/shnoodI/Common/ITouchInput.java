package shnoodI.Common;

import javax.microedition.khronos.opengles.GL10;

import android.view.MotionEvent;

import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;

public interface ITouchInput {

	public abstract void touchInput(MotionEvent e, vector2d alignedTouchPosition);
}