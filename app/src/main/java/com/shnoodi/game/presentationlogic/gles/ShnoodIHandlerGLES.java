package com.shnoodi.game.presentationlogic.gles;

import java.io.IOException;

import javax.microedition.khronos.opengles.GL10;

import com.shnoodi.game.common.geometry.Vector2d;
import com.shnoodi.game.R;
import android.content.Context;
import android.graphics.Color;
import android.opengl.GLES20;
import android.opengl.Matrix;

public class ShnoodIHandlerGLES {
    public int backgroundColor = Color.rgb(5, 5, 5);
    public TexFont font;
    public Quad quad;

    public Texture texIDCirclePlane;
    public Texture texIDHollowThickerBallPlane;
    public Texture texIDQuadPlane;
    public Texture texIDButtonArrowPlane;
    public Texture texIDILoveYouShani;
    public Texture texIDGameLayout;

    private ShaderProgram quadProgram;
    private ShaderProgram fontProgram;

    // Orthographic projection stored at setViewOrthagonal time, reused each draw.
    private final float[] orthoMatrix = new float[16];
    // Scratch matrices for per-draw MVP construction.
    private final float[] modelMatrix = new float[16];
    private final float[] mvpMatrix   = new float[16];

    public ShnoodIHandlerGLES(GL10 gl, Context context) {
        initGLESSettings();
        initTextures(gl, context);
        initShaders();
        initTexFont(gl, context);
        initDrawableShapes();
    }

    public void initGLESSettings() {
        GLES20.glClearColor(0f, 0f, 0f, 1f);
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        GLES20.glFrontFace(GLES20.GL_CW);
        GLES20.glCullFace(GLES20.GL_BACK);
    }

    // Keep old signature for callers that pass gl — parameter is ignored.
    public void initGLESSettings(GL10 gl) {
        initGLESSettings();
    }

    private void initShaders() {
        quadProgram = new ShaderProgram(ShaderProgram.VERT_SRC, ShaderProgram.FRAG_QUAD_SRC);
        fontProgram = new ShaderProgram(ShaderProgram.VERT_SRC, ShaderProgram.FRAG_FONT_SRC);
    }

    public void initTexFont(GL10 gl, Context context) {
        font = new TexFont(context, gl);
        try {
            font.LoadFont("Arial-alpha.bff", gl);
        } catch (IOException e) {
            e.printStackTrace();
        }
        font.setRenderingContext(fontProgram, orthoMatrix, quad != null ? quad : new Quad());
    }

    public void initTextures(GL10 gl, Context context) {
        texIDCirclePlane = TextureLoader.loadTexture(gl, context,
                R.drawable.texture_circle_white_300x300);
        texIDHollowThickerBallPlane = TextureLoader.loadTexture(gl, context,
                R.drawable.texture_thick_hollow_circle_white_300x300);
        texIDQuadPlane = TextureLoader.loadTexture(gl, context,
                R.drawable.background_white);
        texIDButtonArrowPlane = TextureLoader.loadTexture(gl, context,
                R.drawable.button_arrow);
        texIDILoveYouShani = TextureLoader.loadTexture(gl, context,
                R.drawable.i_love_u_shani_flip_h);
        texIDGameLayout = TextureLoader.loadTexture(gl, context,
                R.drawable.game_background_table_image_800x480_wood_table_shnoodi);
    }

    public void initDrawableShapes() {
        quad = new Quad();
        // Update font's quad reference now that quad is created.
        if (font != null) {
            font.setRenderingContext(fontProgram, orthoMatrix, quad);
        }
    }

    public void setViewOrthagonal(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        Matrix.orthoM(orthoMatrix, 0, 0f, (float) width, 0f, (float) height, -1f, 100f);
    }

    // Dead-code path — perspective is not used by the game.
    public void setViewPerspective(GL10 gl, int width, int height) { }

    public void gluOrtho2D(GL10 gl, int width, int height) { }

    public void gluPerspective(GL10 gl, int width, int height, float near, float far) { }

    public void gluLookAt(GL10 gl, float positionX, float positionY,
            float positionZ, float zentrumX, float zentrumY, float zentrumZ,
            float upX, float upY, float upZ) { }

    public int getFontTextWidth(String text) {
        return font.GetTextLength(text);
    }

    public int getFontTextHeight() {
        return font.GetTextHeight();
    }

    public void frameInit(GL10 gl) {
        GLES20.glClearColor(
                (float) Color.red(backgroundColor)   / 255f,
                (float) Color.green(backgroundColor) / 255f,
                (float) Color.blue(backgroundColor)  / 255f,
                0.7f);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
    }

    public void drawGLESText(GL10 gl, int x, int y, String text, float scale, int color) {
        font.SetScale(scale);
        font.SetCursor(x, y);
        font.SetPolyColor(
                (float) Color.red(color)   / 255f,
                (float) Color.green(color) / 255f,
                (float) Color.blue(color)  / 255f);
        font.Print(gl, text);
        font.SetScale(1.0f);
    }

    public void drawGLESQuad(GL10 gl, float x, float y, float width, float height,
            float angle, int color, Texture texture) {

        // Build model matrix: translate → rotate → scale
        Matrix.setIdentityM(modelMatrix, 0);
        Matrix.translateM(modelMatrix, 0, x, y, 0f);
        Matrix.rotateM(modelMatrix, 0, angle / (float) Math.PI * 180f, 0f, 0f, 1f);
        Matrix.scaleM(modelMatrix, 0,
                width  / quad.getDiameter(),
                height / quad.getDiameter(),
                1f);
        Matrix.multiplyMM(mvpMatrix, 0, orthoMatrix, 0, modelMatrix, 0);

        quadProgram.use();
        GLES20.glUniformMatrix4fv(quadProgram.uMVP, 1, false, mvpMatrix, 0);
        GLES20.glUniform4f(quadProgram.uColor,
                (float) Color.red(color)   / 255f,
                (float) Color.green(color) / 255f,
                (float) Color.blue(color)  / 255f,
                (float) Color.alpha(color) / 255f);
        // Full UV coverage for regular quads
        GLES20.glUniform2f(quadProgram.uUVOffset, 0f, 0f);
        GLES20.glUniform2f(quadProgram.uUVScale,  1f, 1f);
        GLES20.glUniform1i(quadProgram.uTexture, 0);

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture.texID);

        quad.draw(gl);
    }

    public void drawGLESLine_UsingQuadTex(GL10 gl, Vector2d p1, Vector2d p2,
            float width, int color) {
        float x = (float) ((p1.X + p2.X) / 2f);
        float y = (float) ((p1.Y + p2.Y) / 2f);
        float angle = (float) Math.atan2(p1.Y - p2.Y, p1.X - p2.X);
        float lineLength = (float) Math.sqrt(
                Math.pow(p1.X - p2.X, 2) + Math.pow(p1.Y - p2.Y, 2));
        drawGLESQuad(gl, x, y, lineLength, width, angle, color, texIDQuadPlane);
    }

    public void drawGLESCircle_UsingQuadTex(GL10 gl, Vector2d loc, float r,
            int color, Texture texture) {
        drawGLESQuad(gl, (float) loc.X, (float) loc.Y, r * 2f, r * 2f, 0f, color, texture);
    }

    public void drawGLESArrow_UsingLine(GL10 gl, Vector2d p1, Vector2d p2,
            float width, int color, float tipSize, Boolean ratioToLength,
            double arrowTipOpenAngle) {
        drawGLESLine_UsingQuadTex(gl, p1, p2, width, color);
        if (ratioToLength) {
            Vector2d tipTemplate = Vector2d.Sub(p2, p1).Scale(tipSize).RotateLeft(Math.PI);
            drawGLESLine_UsingQuadTex(gl, p2,
                    Vector2d.Add(p2, Vector2d.RotateLeft(tipTemplate, arrowTipOpenAngle)),
                    width, color);
            drawGLESLine_UsingQuadTex(gl, p2,
                    Vector2d.Add(p2, Vector2d.RotateRight(tipTemplate, arrowTipOpenAngle)),
                    width, color);
        } else {
            Vector2d tipTemplate = Vector2d.Sub(p2, p1).Normal().Scale(tipSize).RotateLeft(Math.PI);
            drawGLESLine_UsingQuadTex(gl, p2,
                    Vector2d.Add(p2, Vector2d.RotateLeft(tipTemplate, arrowTipOpenAngle)),
                    width, color);
            drawGLESLine_UsingQuadTex(gl, p2,
                    Vector2d.Add(p2, Vector2d.RotateRight(tipTemplate, arrowTipOpenAngle)),
                    width, color);
        }
    }
}
