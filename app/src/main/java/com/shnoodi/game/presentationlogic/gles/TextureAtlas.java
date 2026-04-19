package com.shnoodi.game.presentationlogic.gles;

import javax.microedition.khronos.opengles.GL10;
import android.content.Context;
import com.shnoodi.game.R;

public class TextureAtlas {

    // UV regions — regenerate by running: python scripts/build_atlas.py
    // Format: { uOffset, vOffset, uScale, vScale }
    // vOffset = (atlasH - texH) / atlasH  — accounts for TextureLoader's vertical flip
    private static final float[] R_CIRCLE = { 0.000000f, 0.414062f, 0.292969f, 0.585938f };
    private static final float[] R_RING   = { 0.294922f, 0.414062f, 0.292969f, 0.585938f };
    private static final float[] R_WHITE  = { 0.589844f, 0.960938f, 0.019531f, 0.039062f };
    private static final float[] R_ARROW  = { 0.611328f, 0.414062f, 0.292969f, 0.585938f };

    public final Texture circle;
    public final Texture ring;
    public final Texture white;
    public final Texture arrow;

    public TextureAtlas(GL10 gl, Context context) {
        Texture base = TextureLoader.loadTexture(gl, context, R.drawable.texture_atlas);
        circle = sub(base, R_CIRCLE);
        ring   = sub(base, R_RING);
        white  = sub(base, R_WHITE);
        arrow  = sub(base, R_ARROW);
    }

    private static Texture sub(Texture base, float[] r) {
        return new Texture(base.texID, base.texSize,
                new TextureRegion(r[0], r[1], r[2], r[3]));
    }
}
