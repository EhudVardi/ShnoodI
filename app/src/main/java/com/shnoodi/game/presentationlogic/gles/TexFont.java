//  Android BFF Loader/Renderer v1.07
//  Copyright 2011 Karl Walsh
//
//  Licensed under the Apache License, Version 2.0 (the "License");
//  you may not use this file except in compliance with the License.
//  You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
//  Unless required by applicable law or agreed to in writing, software
//  distributed under the License is distributed on an "AS IS" BASIS,
//  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
//  See the License for the specific language governing permissions and
//  limitations under the License.

package com.shnoodi.game.presentationlogic.gles;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

import javax.microedition.khronos.opengles.GL10;

import android.content.Context;
import android.content.res.AssetManager;
import android.opengl.GLES20;
import android.opengl.Matrix;

public class TexFont {
    Context mContext;
    float xScale, yScale;
    int fntTexWidth, fntTexHeight;
    int fntCellWidth, fntCellHeight;
    int BPP, firstCharOffset, colCount;
    int[] charWidth;
    int texID;
    float redVal, greenVal, blueVal;
    int curX, curY;

    // Set by ShnoodIHandlerGLES after shader programs are compiled.
    private ShaderProgram fontProg;
    private float[] orthoMatrix;
    private Quad quad;

    // Scratch matrices reused per glyph to avoid allocation.
    private final float[] modelMatrix = new float[16];
    private final float[] mvpMatrix   = new float[16];

    public TexFont(Context context, GL10 gl) {
        mContext = context;
        redVal = greenVal = blueVal = 1.0f;
        curX = curY = 0;
        xScale = yScale = 1.0f;
        charWidth = new int[256];

        int[] temp = new int[1];
        GLES20.glGenTextures(1, temp, 0);
        texID = temp[0];

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texID);
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST);
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST);
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
    }

    public void setRenderingContext(ShaderProgram prog, float[] ortho, Quad q) {
        fontProg = prog;
        orthoMatrix = ortho;
        quad = q;
    }

    // BFF files should be placed in the assets folder to be picked up by this function
    public Boolean LoadFontAlt(String fontName, GL10 gl) throws IOException {
        int bytesRead;
        byte[] head = new byte[20];

        try {
            AssetManager am = mContext.getAssets();
            InputStream uStream = am.open(fontName, AssetManager.ACCESS_BUFFER);

            bytesRead = uStream.read(head, 0, 20);
            if (bytesRead < 20) {
                throw new IOException("Header read failed");
            }

            ByteBuffer headBuf = ByteBuffer.wrap(head);

            int h0 = getUnsignedByteVal(headBuf.get());
            int h1 = getUnsignedByteVal(headBuf.get());
            if (h0 != 0xBF || h1 != 0xF2) {
                uStream.close();
                throw new IOException("Bad header signature");
            }

            fntTexWidth  = flipEndian(headBuf.getInt());
            fntTexHeight = flipEndian(headBuf.getInt());
            fntCellWidth  = flipEndian(headBuf.getInt());
            fntCellHeight = flipEndian(headBuf.getInt());

            if (fntCellWidth <= 0 || fntCellHeight <= 0) {
                throw new IOException("Invalid header content");
            }

            colCount = fntTexWidth / fntCellWidth;
            BPP = getUnsignedByteVal(headBuf.get());
            firstCharOffset = getUnsignedByteVal(headBuf.get());

            for (int wLoop = 0; wLoop < 256; ++wLoop) {
                charWidth[wLoop] = uStream.read();
            }

            int bitLen = (fntTexHeight * fntTexWidth) * (BPP / 8);
            byte bits[] = new byte[bitLen];
            uStream.read(bits, 0, bitLen);
            uStream.close();

            ByteBuffer pix = ByteBuffer.allocate(bits.length);
            int lineLen = fntTexWidth * (BPP / 8);
            for (int lines = fntTexHeight - 1; lines > 0; --lines) {
                pix.put(bits, lines * lineLen, lineLen);
            }
            pix.rewind();

            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texID);
            uploadFontTexture(pix);

        } catch (java.io.EOFException e) {
            throw e;
        } catch (java.io.IOException e) {
            throw e;
        }

        return true;
    }

    // BFF files should be placed in the assets folder to be picked up by this function
    public Boolean LoadFont(String fontName, GL10 gl) throws IOException {
        AssetManager am = mContext.getAssets();
        InputStream uStream = am.open(fontName, AssetManager.ACCESS_BUFFER);
        DataInputStream in = new DataInputStream(uStream);

        int h0 = in.readUnsignedByte();
        int h1 = in.readUnsignedByte();
        if (h0 != 0xBF || h1 != 0xF2) {
            in.close();
            return false;
        }

        fntTexWidth  = flipEndian(in.readInt());
        fntTexHeight = flipEndian(in.readInt());
        fntCellWidth  = flipEndian(in.readInt());
        fntCellHeight = flipEndian(in.readInt());

        if (fntCellWidth <= 0 || fntCellHeight <= 0) {
            throw new IOException("Invalid header content");
        }

        colCount = fntTexWidth / fntCellWidth;
        BPP = in.readUnsignedByte();
        firstCharOffset = in.readUnsignedByte();

        for (int wLoop = 0; wLoop < 256; ++wLoop) {
            charWidth[wLoop] = in.readUnsignedByte();
        }

        int bitLen = (fntTexHeight * fntTexWidth) * (BPP / 8);
        byte bits[] = new byte[bitLen];
        in.read(bits, 0, bitLen);
        in.close();

        ByteBuffer pix = ByteBuffer.allocate(bits.length);
        int lineLen = fntTexWidth * (BPP / 8);
        for (int lines = fntTexHeight - 1; lines > 0; --lines) {
            pix.put(bits, lines * lineLen, lineLen);
        }
        pix.rewind();

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texID);
        uploadFontTexture(pix);

        return true;
    }

    private void uploadFontTexture(ByteBuffer pix) {
        switch (BPP) {
        case 8:
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_ALPHA,
                    fntTexWidth, fntTexHeight, 0,
                    GLES20.GL_ALPHA, GLES20.GL_UNSIGNED_BYTE, pix);
            break;
        case 24:
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGB,
                    fntTexWidth, fntTexHeight, 0,
                    GLES20.GL_RGB, GLES20.GL_UNSIGNED_BYTE, pix);
            break;
        case 32:
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA,
                    fntTexWidth, fntTexHeight, 0,
                    GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pix);
            break;
        }
    }

    int flipEndian(int val) {
        return (val >>> 24) | (val << 24) | ((val << 8) & 0x00FF0000)
                | ((val >> 8) & 0x0000FF00);
    }

    int getUnsignedByteVal(byte val) {
        if (val < 0) return 256 + val;
        return val;
    }

    public void SetScale(float scaleVal) {
        xScale = yScale = scaleVal;
    }

    public void SetScale(float xScaleVal, float yScaleVal) {
        xScale = xScaleVal;
        yScale = yScaleVal;
    }

    public void SetPolyColor(float red, float green, float blue) {
        redVal = red;
        greenVal = green;
        blueVal = blue;
    }

    public void SetCursor(int x, int y) {
        curX = x;
        curY = y;
    }

    public void Print(GL10 gl, String text) {
        float xPos = curX;
        float cellWidth  = fntCellWidth  * xScale;
        float cellHeight = fntCellHeight * yScale;

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texID);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);

        fontProg.use();
        GLES20.glUniform1i(fontProg.uTexture, 0);
        GLES20.glUniform4f(fontProg.uColor, redVal, greenVal, blueVal, 1.0f);

        for (int index = 0; index < text.length(); ++index) {
            int glyph = text.charAt(index) - firstCharOffset;
            int col   = glyph % colCount;
            int row   = (glyph / colCount) + 1;

            // Normalized UV rect for this glyph cell in the font texture.
            float u0 = (float)(col       * fntCellWidth)  / fntTexWidth;
            float u1 = (float)((col + 1) * fntCellWidth)  / fntTexWidth;
            float v0 = (float)(fntTexHeight -  row      * fntCellHeight) / fntTexHeight;
            float v1 = (float)(fntTexHeight - (row - 1) * fntCellHeight) / fntTexHeight;

            GLES20.glUniform2f(fontProg.uUVOffset, u0, v0);
            GLES20.glUniform2f(fontProg.uUVScale,  u1 - u0, v1 - v0);

            // Quad is centered at origin; translate to glyph center on screen.
            float cx = xPos + cellWidth  / 2f;
            float cy = curY + cellHeight / 2f;
            Matrix.setIdentityM(modelMatrix, 0);
            Matrix.translateM(modelMatrix, 0, cx, cy, 0f);
            Matrix.scaleM(modelMatrix, 0,
                    cellWidth  / quad.getDiameter(),
                    cellHeight / quad.getDiameter(),
                    1f);
            Matrix.multiplyMM(mvpMatrix, 0, orthoMatrix, 0, modelMatrix, 0);
            GLES20.glUniformMatrix4fv(fontProg.uMVP, 1, false, mvpMatrix, 0);

            quad.draw(gl);

            xPos += xScale * charWidth[glyph + firstCharOffset];
        }

        curX = (int) xPos;
    }

    public void PrintAt(GL10 gl, String text, int x, int y) {
        SetCursor(x, y);
        Print(gl, text);
    }

    public int GetTextLength(String text) {
        float len = 0.0f;
        for (int index = 0; index < text.length(); ++index) {
            len += xScale * charWidth[(int) text.charAt(index)];
        }
        return (int) len;
    }

    public int GetTextHeight() {
        return (int) (fntCellHeight * yScale);
    }
}
