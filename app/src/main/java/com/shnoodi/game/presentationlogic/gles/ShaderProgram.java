package com.shnoodi.game.presentationlogic.gles;

import android.opengl.GLES20;

public class ShaderProgram {

    // ---- Vertex shader (shared) -- UV offset+scale supports per-glyph crop --
    public static final String VERT_SRC =
        "attribute vec2 a_Position;\n" +
        "attribute vec2 a_TexCoord;\n" +
        "uniform mat4 u_MVP;\n" +
        "uniform vec2 u_UVOffset;\n" +
        "uniform vec2 u_UVScale;\n" +
        "varying vec2 v_TexCoord;\n" +
        "void main() {\n" +
        "    gl_Position = u_MVP * vec4(a_Position, 0.0, 1.0);\n" +
        "    v_TexCoord = u_UVOffset + a_TexCoord * u_UVScale;\n" +
        "}\n";

    // ---- Fragment shader: textured quad (balls, walls, buttons) --------------
    public static final String FRAG_QUAD_SRC =
        "precision mediump float;\n" +
        "varying vec2 v_TexCoord;\n" +
        "uniform sampler2D u_Texture;\n" +
        "uniform vec4 u_Color;\n" +
        "void main() {\n" +
        "    gl_FragColor = texture2D(u_Texture, v_TexCoord) * u_Color;\n" +
        "}\n";

    // ---- Fragment shader: 8-bit BFF font -- glyph mask is in alpha channel --
    public static final String FRAG_FONT_SRC =
        "precision mediump float;\n" +
        "varying vec2 v_TexCoord;\n" +
        "uniform sampler2D u_Texture;\n" +
        "uniform vec4 u_Color;\n" +
        "void main() {\n" +
        "    float alpha = texture2D(u_Texture, v_TexCoord).a;\n" +
        "    gl_FragColor = vec4(u_Color.rgb, u_Color.a * alpha);\n" +
        "}\n";

    // -------------------------------------------------------------------------

    public final int programHandle;
    public final int uMVP;
    public final int uColor;
    public final int uTexture;
    public final int uUVOffset;
    public final int uUVScale;
    // attribute locations are fixed via glBindAttribLocation before link
    public static final int A_POSITION = 0;
    public static final int A_TEX_COORD = 1;

    public ShaderProgram(String vertSrc, String fragSrc) {
        int vert = compile(GLES20.GL_VERTEX_SHADER, vertSrc);
        int frag = compile(GLES20.GL_FRAGMENT_SHADER, fragSrc);

        programHandle = GLES20.glCreateProgram();
        GLES20.glAttachShader(programHandle, vert);
        GLES20.glAttachShader(programHandle, frag);
        GLES20.glBindAttribLocation(programHandle, A_POSITION, "a_Position");
        GLES20.glBindAttribLocation(programHandle, A_TEX_COORD, "a_TexCoord");
        GLES20.glLinkProgram(programHandle);

        int[] status = new int[1];
        GLES20.glGetProgramiv(programHandle, GLES20.GL_LINK_STATUS, status, 0);
        if (status[0] == 0) {
            String log = GLES20.glGetProgramInfoLog(programHandle);
            GLES20.glDeleteProgram(programHandle);
            throw new RuntimeException("Shader link failed: " + log);
        }

        GLES20.glDeleteShader(vert);
        GLES20.glDeleteShader(frag);

        uMVP      = GLES20.glGetUniformLocation(programHandle, "u_MVP");
        uColor    = GLES20.glGetUniformLocation(programHandle, "u_Color");
        uTexture  = GLES20.glGetUniformLocation(programHandle, "u_Texture");
        uUVOffset = GLES20.glGetUniformLocation(programHandle, "u_UVOffset");
        uUVScale  = GLES20.glGetUniformLocation(programHandle, "u_UVScale");
    }

    public void use() {
        GLES20.glUseProgram(programHandle);
    }

    private static int compile(int type, String src) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, src);
        GLES20.glCompileShader(shader);
        int[] status = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
        if (status[0] == 0) {
            String log = GLES20.glGetShaderInfoLog(shader);
            GLES20.glDeleteShader(shader);
            throw new RuntimeException("Shader compile failed: " + log);
        }
        return shader;
    }
}
