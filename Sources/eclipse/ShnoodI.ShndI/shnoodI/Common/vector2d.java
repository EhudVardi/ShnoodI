package shnoodI.Common;

import android.graphics.PointF;

public class vector2d
{
    public double X;
    public double Y;

    public vector2d(vector2d v)
    {
        this.X = v.X;
        this.Y = v.Y;
    }

    public vector2d(double X, double Y)
    {
        this.X = X;
        this.Y = Y;
    }

    public vector2d()
    {
        this.X = 0;
        this.Y = 0;
    }

    public static vector2d Add(vector2d v1, vector2d v2)
    {
        return new vector2d(v1.X + v2.X, v1.Y + v2.Y);
    }

    public vector2d Add(vector2d v2)
    {
        this.X += v2.X;
        this.Y += v2.Y;
        return this;
    }

    /// <summary>
    /// subtract v1 from v2 (v2 - v1)
    /// </summary>
    /// <param name="v2"></param>
    /// <param name="v1"></param>
    /// <returns></returns>
    public static vector2d Sub(vector2d v2, vector2d v1)
    {
        return new vector2d(v2.X - v1.X, v2.Y - v1.Y);
    }

    /// <summary>
    /// subtract v1 from this vector (this - v1)
    /// </summary>
    /// <param name="v2"></param>
    /// <param name="v1"></param>
    /// <returns></returns>
    public vector2d Sub(vector2d v1)
    {
        this.X = this.X - v1.X;
        this.Y = this.Y - v1.Y;
        return this;
    }

    /// <summary>
    /// returns the dot product of v1 and v2
    /// </summary>
    /// <param name="v1"></param>
    /// <param name="v2"></param>
    /// <returns></returns>
    public static double Dot(vector2d v1, vector2d v2)
    {
        return v1.X * v2.X + v1.Y * v2.Y;
    }

    /// <summary>
    /// returns normal of vector v1
    /// </summary>
    /// <param name="v1"></param>
    /// <param name="v2"></param>
    /// <returns></returns>
    public static vector2d Normal(vector2d v1)
    {
        return new vector2d(v1.X, v1.Y).Scale(1 / v1.Length());
    }
    public vector2d Normal()
    {
        this.Scale(1 / this.Length());
        return this;
    }

    private static double pow2(double num)
    {
        return num * num;
    }

    /// <summary>
    /// returns the length of the vector as a scalar
    /// </summary>
    /// <returns></returns>
    public double Length()
    {
        return Math.sqrt(pow2(this.X) + pow2(this.Y));
    }

    /// <summary>
    /// scale vector v1 with scale
    /// </summary>
    /// <param name="v1"></param>
    /// <param name="v2"></param>
    /// <returns></returns>
    public vector2d Scale(vector2d v1, double scale)
    {
        return new vector2d(v1.X * scale, v1.Y * scale);
    }
    public vector2d Scale(double scale)
    {
        this.X *= scale;
        this.Y *= scale;
        return this;
    }

    /// <summary>
    /// returns a 90 degree counter-clockwise rotated vector to v
    /// </summary>
    /// <param name="v1"></param>
    /// <param name="v2"></param>
    /// <returns></returns>
    public vector2d LeftPerp(vector2d v)
    {
        return new vector2d(v.Y, -v.X);
    }
    public vector2d LeftPerp()
    {
        double x = this.Y;
        double y = -this.X;
        this.X = x;
        this.Y = y;
        return this;
    }

    /// <summary>
    /// returns a 90 degree clockwise rotated vector to v
    /// </summary>
    /// <param name="v1"></param>
    /// <param name="v2"></param>
    /// <returns></returns>
    public static vector2d LeftPerpRightPerp(vector2d v)
    {
        return new vector2d(-v.Y, v.X);
    }
    public vector2d RightPerp()
    {
        double x = -this.Y;
        double y = this.X;
        this.X = x;
        this.Y = y;
        return this;
    }

    /// <summary>
    /// returns a rotated vector by angle
    /// </summary>
    /// <param name="v1"></param>
    /// <param name="v2"></param>
    /// <returns></returns>
    public static vector2d RotateLeft(vector2d v, double angle)
    {
        double cos0 = Math.cos(angle);
        double sin0 = Math.sin(angle);

        return new vector2d(cos0 * v.X - sin0 * v.Y,
                            sin0 * v.X + cos0 * v.Y);

    }
    public vector2d RotateLeft(double angle)
    {
        double cos0 = Math.cos(angle);
        double sin0 = Math.sin(angle);

        double x = cos0 * this.X - sin0 * this.Y;
        double y = sin0 * this.X + cos0 * this.Y;
        this.X = x;
        this.Y = y;

        return this;
    }

    /// <summary>
    /// returns a rotated vector by angle
    /// </summary>
    /// <param name="v1"></param>
    /// <param name="v2"></param>
    /// <returns></returns>
    public static vector2d RotateRight(vector2d v, double angle)
    {
        return vector2d.RotateLeft(v, -angle);
    }
    public vector2d RotateRight(double angle)
    {
        this.RotateLeft(-angle);
        return this;
    }

    public PointF getPointF()
    {
        return new PointF((float)this.X, (float)this.Y);
    }

}
