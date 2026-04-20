# gles — Agent Reference

OpenGL ES 2.0 drawing primitives, shader programs, texture atlas, and BFF font renderer.

## Classes

| Class | Role |
|---|---|
| `ShnoodIHandlerGLES` | GLES20 drawing API facade |
| `ShaderProgram` | Shader compile/link/uniform accessors |
| `TextureAtlas` | Loads atlas PNG, slices 4 sub-textures |
| `TextureRegion` | UV sub-region (uOffset, vOffset, uScale, vScale) |
| `Texture` | texID + texSize + TextureRegion |
| `TextureLoader` | Bitmap → GL texture (applies vertical flip) |
| `TexFont` | BFF binary font renderer |
| `Quad` | 4-vertex VBO quad (base drawable) |
| `Circle` / `Triangle` | Geometry helpers built on Quad |

## Shaders (ShaderProgram.java)

Two programs: `quadProgram` (sprites) and `fontProgram` (glyphs).

**Shared vertex shader:**
```glsl
attribute vec2 a_Position;
attribute vec2 a_TexCoord;
uniform mat4 u_MVP;
uniform vec2 u_UVOffset;
uniform vec2 u_UVScale;
varying vec2 v_TexCoord;
void main() {
    gl_Position = u_MVP * vec4(a_Position, 0.0, 1.0);
    v_TexCoord = u_UVOffset + a_TexCoord * u_UVScale;
}
```

**Quad fragment:** `gl_FragColor = texture2D(u_Texture, v_TexCoord) * u_Color;`

**Font fragment:** `float alpha = texture2D(u_Texture, v_TexCoord).r; gl_FragColor = vec4(u_Color.rgb, u_Color.a * alpha);`

## Texture Atlas

Single 1024×512 RGBA PNG at `res/drawable-nodpi/texture_atlas.png`. Packed by `scripts/build_atlas.py`.

| Name | Source | Size | uOff | vOff | uScale | vScale |
|---|---|---|---|---|---|---|
| CIRCLE | texture_circle_white_300x300.png | 300×300 | 0.000000 | 0.414062 | 0.292969 | 0.585938 |
| RING | texture_thick_hollow_circle_white_300x300.png | 300×300 | 0.294922 | 0.414062 | 0.292969 | 0.585938 |
| WHITE | background_white.png | 20×20 | 0.589844 | 0.960938 | 0.019531 | 0.039062 |
| ARROW | button_arrow.png | 300×300 | 0.611328 | 0.414062 | 0.292969 | 0.585938 |

**vOffset formula:** `(atlasH - texH) / atlasH`

This accounts for `TextureLoader`'s vertical bitmap flip. OpenGL has V=0 at the bottom; Android bitmaps are top-origin. After the flip, a 300px sub-texture placed at y=0 (image top) lands at GPU V≈0.414–1.0, not 0–0.586. Using vOffset=0 causes the top half of every sprite to sample empty atlas space.

Not in atlas (loaded individually): `i_love_u_shani`, `game_background`.

## Draw Call for a Sprite

```java
ShnoodIHandlerGLES.drawGLESQuad(gl, x, y, w, h, rotation, texture, r, g, b, a)
  // Build MVP: orthoMatrix × translateM × rotateM × scaleM
  quadProgram.use()
  glUniformMatrix4fv(u_MVP, mvp)
  glUniform4f(u_Color, r, g, b, a)
  glUniform2f(u_UVOffset, texture.region.uOffset, texture.region.vOffset)
  glUniform2f(u_UVScale,  texture.region.uScale,  texture.region.vScale)
  glBindTexture(texture.texID)
  quad.draw(gl)   // VBO: 4 vertices, 2 triangles
```

## Projection

Orthographic 2D: `Matrix.orthoM(mvp, 0, 0, width, 0, height, -1, 100)` — origin top-left, x right, y down (matches Android screen coordinates).

## TexFont

Loads `.bff` binary font file (Arial-alpha.bff). Font texture uses GL_ALPHA 8-bit format. Fragment shader masks glyph shape via alpha channel. Methods: `LoadFont()`, `SetCursor()`, `SetScale()`, `SetPolyColor()`, `Print(GL10, String)`.

## TextureLoader

Flips every bitmap vertically before `glTexImage2D`. This is a one-time load-time flip; all UV math must account for it (see vOffset formula above).
