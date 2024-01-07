package shnoodI.GLES;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.opengl.GLUtils;

public class Texture {

	public int texID;
	public vector2d texSize;
	
	public Texture(int texID, vector2d texSize)
	{
		this.texID = texID;
		this.texSize = texSize;
	}
	
}
