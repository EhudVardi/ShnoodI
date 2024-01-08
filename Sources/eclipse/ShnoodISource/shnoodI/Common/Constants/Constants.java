package shnoodI.Common.Constants;


public class Constants
{
	/* a nano (10e-9) scale unit */
    public static double NANO_EPSILON = 0.000000001;
    
    /* used for The maximum distance two balls can be apart and still be considered colliding */
    public static double EPSILON = NANO_EPSILON * 1.0;
    
    /* a single cue shot rotation level */
    public static double rotateAngleSlow = Math.PI / 40000;
    public static double rotateAngleMedium = Math.PI / 2000;
    public static double rotateAngleFast = Math.PI / 100;
    
    
    /* table to ball constant friction */
    public static final double friction = 0.027;
	
    /* table to ball constant friction */
    public static float cueSpeedHintLength = 80f;
    
    /* table to ball constant friction */
    public static double maxCueHitSpeed = 40f;
    
    /*  */
    public static double speedLowThreshold = 100000000 * Constants.NANO_EPSILON;
    
    public static int[] Colors = new int[] {android.graphics.Color.RED , android.graphics.Color.BLUE, android.graphics.Color.GREEN};
    
}
