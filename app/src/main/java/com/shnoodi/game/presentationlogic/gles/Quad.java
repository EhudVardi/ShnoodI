package com.shnoodi.game.presentationlogic.gles;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

import javax.microedition.khronos.opengles.GL10;

import android.opengl.GLES20;

public class Quad {

    public float quadRadious = 10f;

    // x,y,z per vertex (z always 0)
    private float[] vertices = {
        -quadRadious, -quadRadious, 0.0f,   // 0, Left Bottom
        -quadRadious,  quadRadious, 0.0f,   // 1, Left Top
         quadRadious,  quadRadious, 0.0f,   // 2, Right Top
         quadRadious, -quadRadious, 0.0f,   // 3, Right Bottom
    };

    private short[] indices = { 0, 1, 2, 0, 2, 3 };

    // Base UVs covering [0,1]×[0,1]; shader transforms via u_UVOffset+u_UVScale
    private float[] uvs = { 0, 0,  0, 1,  1, 1,  1, 0 };

    private FloatBuffer vertexBuffer;
    private ShortBuffer indexBuffer;
    private FloatBuffer texBuffer;

    public Quad() {
        ByteBuffer vbb = ByteBuffer.allocateDirect(vertices.length * 4);
        vbb.order(ByteOrder.nativeOrder());
        vertexBuffer = vbb.asFloatBuffer();
        vertexBuffer.put(vertices);
        vertexBuffer.position(0);

        ByteBuffer ibb = ByteBuffer.allocateDirect(indices.length * 2);
        ibb.order(ByteOrder.nativeOrder());
        indexBuffer = ibb.asShortBuffer();
        indexBuffer.put(indices);
        indexBuffer.position(0);

        ByteBuffer tbb = ByteBuffer.allocateDirect(uvs.length * 4);
        tbb.order(ByteOrder.nativeOrder());
        texBuffer = tbb.asFloatBuffer();
        texBuffer.put(uvs);
        texBuffer.position(0);
    }

    public void draw(GL10 gl) {
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);

        // Ensure no VBO is bound so the Buffer pointers below are treated as
        // client-side arrays (valid in GLES 2.0).
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0);

        // Position: 3 floats per vertex, stride=12, read only x and y (size=2)
        // z is always 0 so skipping it keeps the same visual result.
        GLES20.glVertexAttribPointer(ShaderProgram.A_POSITION, 2,
                GLES20.GL_FLOAT, false, 12, vertexBuffer);
        GLES20.glEnableVertexAttribArray(ShaderProgram.A_POSITION);

        // Tex coord: 2 floats per vertex
        GLES20.glVertexAttribPointer(ShaderProgram.A_TEX_COORD, 2,
                GLES20.GL_FLOAT, false, 0, texBuffer);
        GLES20.glEnableVertexAttribArray(ShaderProgram.A_TEX_COORD);

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indices.length,
                GLES20.GL_UNSIGNED_SHORT, indexBuffer);

        GLES20.glDisableVertexAttribArray(ShaderProgram.A_POSITION);
        GLES20.glDisableVertexAttribArray(ShaderProgram.A_TEX_COORD);
    }

    public float getDiameter() {
        return 2f * quadRadious;
    }

    public float getRadious() {
        return quadRadious;
    }
}
