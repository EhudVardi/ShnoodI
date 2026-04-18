package com.shnoodi.game.common.geometry;

public class Surface2D {

	// static geometric methods
	public static Vector2d inCircleRange(Vector2d Ct, Vector2d circleCenter,
			double circleRadious) {
		Vector2d ans = Vector2d.Sub(Ct, circleCenter);
		return ans.Length() < circleRadious ? ans : null;
	}

	public static double inSegmentRange(Vector2d Ct, Vector2d P1, Vector2d P2,
			double segmentWidth) {

		Vector2d P1Ct = Vector2d.Sub(Ct, P1);
		Vector2d P2Ct = Vector2d.Sub(Ct, P2);

		Vector2d P1P2n = Vector2d.Sub(P2, P1).Normal();

		double distFromStartPerp = Vector2d.Dot(P1P2n, P1Ct);
		double distFromEndPerp = Vector2d.Dot(P1P2n, P2Ct);
		double distFromRulerLine = Math.abs(Vector2d.Dot(
				Vector2d.LeftPerp(P1P2n), P1Ct));
		Boolean inSegmentRange = distFromStartPerp > 0.0
				&& distFromEndPerp < 0.0 && distFromRulerLine < segmentWidth;

		if (inSegmentRange) {
			return distFromStartPerp;
		} else {
			return -1;
		}
	}

	public static Boolean inRectabgleRange(Vector2d Ct,
			Vector2d tableButtomLeft, Vector2d tableTopRight) {
		return Vector2d.vectorInRectangle(Ct, tableButtomLeft, tableTopRight);
	}
}
