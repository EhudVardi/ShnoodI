package shnoodI.Common;


public class Constants
{
    /* The maximum distance two balls can be apart and still be considered colliding */
    public static double NANO_EPSILON = 0.000000001;
    /* The amount of delay between frames */
    public static double EPSILON = NANO_EPSILON * 1.0;
    
    /* The amount of delay between frames */
    public static double rotateAngleSlow = Math.PI / 20000;
    public static double rotateAngleMedium = Math.PI / 4000;
    public static double rotateAngleFast = Math.PI / 180;
    
    public static float cueSpeedHintLength = 100f;
    
    
}
