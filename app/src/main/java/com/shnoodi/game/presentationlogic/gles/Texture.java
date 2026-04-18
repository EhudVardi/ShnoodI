package com.shnoodi.game.presentationlogic.gles;

import com.shnoodi.game.common.geometry.Vector2d;

public class Texture {

	public int texID;
	public Vector2d texSize;

	public Texture(int texID, Vector2d texSize) {
		this.texID = texID;
		this.texSize = texSize;
	}

}
