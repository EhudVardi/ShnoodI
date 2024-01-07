package shnoodI.Common;


public class vector2dStatic
{
    public static vector2d Add(vector2d v1, vector2d v2)
    {
        return new vector2d(v1.X + v2.X, v1.Y + v2.Y);
    }

    public static vector2d Sub(vector2d v2, vector2d v1)
    {
        return new vector2d(v2.X - v1.X, v2.Y - v1.Y);
    }

    public static double Dot(vector2d v1, vector2d v2)
    {
        return v1.X * v2.X + v1.Y * v2.Y;
    }

    public static vector2d Normal(vector2d v1)
    {
        return new vector2d(v1.X, v1.Y).Scale(1 / v1.Length());
    }

    public static vector2d Scale(vector2d v1, double scale)
    {
        return new vector2d(v1.X * scale, v1.Y * scale);
    }
    

    public static vector2d LeftPerp(vector2d v)
    {
        return new vector2d(v.Y, -v.X);
    }
    public static vector2d RightPerp(vector2d v)
    {
        return new vector2d(-v.Y, v.X);
    }
    
    public static vector2d RotateLeft(vector2d v, double angle)
    {
        double cos0 = Math.cos(angle);
        double sin0 = Math.sin(angle);

        return new vector2d(cos0 * v.X - sin0 * v.Y,
                            sin0 * v.X + cos0 * v.Y);

    }
    
    public static vector2d RotateRight(vector2d v, double angle)
    {
        return vector2d.RotateLeft(v, -angle);
    }
    
    
    public static double Length(vector2d v)
    {
        return Math.sqrt(Funcs.pow2(v.X) + Funcs.pow2(v.Y));
    }
}
