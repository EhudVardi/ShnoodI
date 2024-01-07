package shnoodI.Common;

import java.util.Random;

public class Funcs
{
    public static Random rand = new Random();
    
    public static double randNext(double min, double max)
    {
        return rand.nextDouble() * (max- min) + min;
    }
    
    public static double pow2(double num)
    {
        return num * num;
    }

}
