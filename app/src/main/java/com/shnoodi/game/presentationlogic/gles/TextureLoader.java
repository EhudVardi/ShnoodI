package com.shnoodi.game.presentationlogic.gles;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.geometry.Vector2d;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.opengl.GLES20;
import android.opengl.GLUtils;

public class TextureLoader {

    public static Texture loadTexture(GL10 gl, Context context, int resource) {
        int[] temp = new int[1];
        GLES20.glGenTextures(1, temp, 0);
        int id = temp[0];

        Matrix flip = new Matrix();
        flip.postScale(1f, -1f);

        Bitmap src = BitmapFactory.decodeResource(context.getResources(), resource);
        Bitmap bmp = Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), flip, true);
        src.recycle();

        Vector2d texSize = new Vector2d(bmp.getWidth(), bmp.getHeight());

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id);

        // GLES 2.0: NPOT textures require GL_CLAMP_TO_EDGE and no mipmaps.
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);

        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
        bmp.recycle();

        return new Texture(id, texSize);
    }
}
