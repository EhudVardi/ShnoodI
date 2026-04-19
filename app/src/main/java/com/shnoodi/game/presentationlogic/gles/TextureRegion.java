package com.shnoodi.game.presentationlogic.gles;

public final class TextureRegion {
    public final float uOffset, vOffset, uScale, vScale;

    public TextureRegion(float uOffset, float vOffset, float uScale, float vScale) {
        this.uOffset = uOffset;
        this.vOffset = vOffset;
        this.uScale  = uScale;
        this.vScale  = vScale;
    }

    public static final TextureRegion FULL = new TextureRegion(0f, 0f, 1f, 1f);
}
