package com.shnoodi.game.common.constants;

import com.shnoodi.game.common.geometry.Vector2d;

public class Values {

	/* Reference resolution all hardcoded game-world coordinates are defined in */
	public static final Vector2d referenceSurfaceSize = new Vector2d(800, 480);
	/* A nano (10e-9) scale unit */
	public static double NANO_EPSILON = 0.000000001;

	/*
	 * Used for The maximum distance two balls can be apart and still be
	 * considered colliding
	 */
	public static double EPSILON = NANO_EPSILON * 1.0;

	/* A single cue shot rotation level */
	public static double rotateAngleSlow = Math.PI / 40000;
	public static double rotateAngleMedium = Math.PI / 2000;
	public static double rotateAngleFast = Math.PI / 100;

	/* Fire cue power factor */
	public static final double fireCuePowerFactor = 2.16;

	/* Table to ball constant friction */
	public static final double friction = 0.027 * 0.7;

	/* Turn result cue ball predicted speed arrow length */
	public static float cueSpeedHintLength = 67f;

	/* The maximum speed the cue ball can be shot */
	public static double maxCueHitSpeed = 30f;

	/* The initial health points each ball gets */
	public static int initialHealthPointsPerBall = 33;

	/* The speed threshold which any object moving below will be stopped */
	public static double speedLowThreshold = 100000000 * NANO_EPSILON;

	/* A color cue that any object which changes color takes the next color from */
	public static int[] Colors = new int[] { android.graphics.Color.RED,
			android.graphics.Color.BLUE, android.graphics.Color.GREEN };
}
