package shnoodI.Common.Geometry;

import android.graphics.PointF;

public class Vector2d
{
    public double X;
    public double Y;

    public Vector2d(Vector2d v)
    {
        this.X = v.X; this.Y = v.Y;
    }

    public Vector2d(double X, double Y)
    {
        this.X = X; this.Y = Y;
    }

    public Vector2d(double angle, double length, Boolean a)
    {
        this.X = length * Math.cos(angle);  this.Y = length * Math.sin(angle); 
    }

    public Vector2d()
    {
        this.X = 0; this.Y = 0;
    }

    /**
     * adds v1 to v2 as a new vector
     * @param v1
     * @param v2
     * @return
     */
    public static Vector2d Add(Vector2d v1, Vector2d v2)
    {
        return new Vector2d(v1.X + v2.X, v1.Y + v2.Y);
    }
    /**
     * adds v2 to this vector
     * @param v2
     * @return
     */
    public Vector2d Add(Vector2d v2)
    {
        this.X += v2.X;
        this.Y += v2.Y;
        return this;
    }

    /**
     * subtract v1 from v2 (v2 - v1)
     * @param v2
     * @param v1
     * @return
     */
    public static Vector2d Sub(Vector2d v2, Vector2d v1)
    {
        return new Vector2d(v2.X - v1.X, v2.Y - v1.Y);
    }
    /**
     * subtract v1 from this vector (this - v1)
     * @param v1
     * @return
     */
    public Vector2d Sub(Vector2d v1)
    {
        this.X = this.X - v1.X;
        this.Y = this.Y - v1.Y;
        return this;
    }

    /**
     * returns the dot product of v1 and v2
     * @param v1
     * @param v2
     * @return
     */
    public static double Dot(Vector2d v1, Vector2d v2)
    {
        return v1.X * v2.X + v1.Y * v2.Y;
    }

    /**
     * returns the normal of vector v1
     * @param v1
     * @return
     */
    public static Vector2d Normal(Vector2d v1)
    {
        return new Vector2d(v1.X, v1.Y).Scale(1 / v1.Length());
    }
    /**
     * returns the normal of this vector
     * @return
     */
    public Vector2d Normal()
    {
        this.Scale(1 / this.Length());
        return this;
    }

    /**
     * returns the length of vector v as scalar
     * @return
     */
    public static double Length(Vector2d v)
    {
        return Math.sqrt(shnoodI.Common.Constants.Functions.pow2(v.X) + shnoodI.Common.Constants.Functions.pow2(v.Y));
    }
    /** returns the length of this vector as a scalar
     * @return
     */
    public double Length()
    {
        return Math.sqrt(shnoodI.Common.Constants.Functions.pow2(this.X) + shnoodI.Common.Constants.Functions.pow2(this.Y));
    }
    
    /**
     * returns the angle of vector v as scalar
     * @return
     */
    public static double Angle(Vector2d v)
    {
        return Math.atan2(v.Y, v.X);
    }
    /** returns the angle of this vector as a scalar
     * @return
     */
    public double Angle()
    {
    	return Math.atan2(this.Y, this.X);
    }
    
    /**
     * scale vector v1 with scale
     * @param v1
     * @param scale
     * @return
     */
    public static Vector2d Scale(Vector2d v1, double scale)
    {
        return new Vector2d(v1.X * scale, v1.Y * scale);
    }
    /**
     * scale this vector with scale
     * @param scale
     * @return
     */
    public Vector2d Scale(double scale)
    {
        this.X *= scale;
        this.Y *= scale;
        return this;
    }

    /**
     * returns a 90 degrees counter-clockwise rotated vector to vector v
     * @param v
     * @return
     */
    public static Vector2d LeftPerp(Vector2d v)
    {
        return new Vector2d(v.Y, -v.X);
    }
    /**
     * rotated this vector 90 degrees counter-clockwise
     * @return
     */
    public Vector2d LeftPerp()
    {
        double x = this.Y;
        double y = -this.X;
        this.X = x;
        this.Y = y;
        return this;
    }

    /**
     * returns a 90 degrees clockwise rotated vector to vector v
     * @param v
     * @return
     */
    public static Vector2d LeftPerpRightPerp(Vector2d v)
    {
        return new Vector2d(-v.Y, v.X);
    }
    /**
     * rotated this vector 90 degrees clockwise
     * @return
     */
    public Vector2d RightPerp()
    {
        double x = -this.Y;
        double y = this.X;
        this.X = x;
        this.Y = y;
        return this;
    }

    /**
     * returns a counter-clockwise rotated vector by angle
     * @param v
     * @param angle
     * @return
     */
    public static Vector2d RotateLeft(Vector2d v, double angle)
    {
        double cos0 = Math.cos(angle);
        double sin0 = Math.sin(angle);

        return new Vector2d(cos0 * v.X - sin0 * v.Y,
                            sin0 * v.X + cos0 * v.Y);

    }
    /**
     * rotate this vector counter-clockwise
     * @param angle
     * @return
     */
    public Vector2d RotateLeft(double angle)
    {
        double cos0 = Math.cos(angle);
        double sin0 = Math.sin(angle);

        double x = cos0 * this.X - sin0 * this.Y;
        double y = sin0 * this.X + cos0 * this.Y;
        this.X = x;
        this.Y = y;

        return this;
    }

    /**
     * returns a clockwise rotated vector by angle
     * @param v
     * @param angle
     * @return
     */
    public static Vector2d RotateRight(Vector2d v, double angle)
    {
        return Vector2d.RotateLeft(v, -angle);
    }
    /**
     * rotate this vector clockwise
     * @param angle
     * @return
     */
    public Vector2d RotateRight(double angle)
    {
        this.RotateLeft(-angle);
        return this;
    }

    
    /** returns the Costheta of the dot product of the vectors
    * @param v1
    * @param v2
    * @param angle
    * @return
    */
   public static double Costheta(Vector2d v1, Vector2d v2)
   {
	   return Dot(v1,v2) / (v1.Length() * v2.Length());
   }
   /**
    * returns the Costheta of the dot product of the vectors
    * @param angle
    * @return
    */
   public double Costheta(Vector2d v)
   {
	   return Dot(this,v) / (this.Length() * v.Length());
   }

   
   public static Boolean vectorInRectangle(Vector2d v, Vector2d rectLocation, Vector2d rectSize)
   {
	   return v.X > rectLocation.X && v.X < rectSize.X && v.Y > rectLocation.Y && v.Y < rectSize.Y;
   }
   public Boolean vectorInRectangle(Vector2d rectLocation, Vector2d rectSize)
   {
	   return this.X > rectLocation.X && this.X < rectSize.X && this.Y > rectLocation.Y && this.Y < rectSize.Y;
   }

   
   
    /**
     * get a pointF object, from this vector
     * @return
     */
    public PointF getPointF()
    {
        return new PointF((float)this.X, (float)this.Y);
    }

    
    public void Set(double x, double y)
    {
    	this.X = x;	
    	this.Y = y;	
    }
    
    public void Set(Vector2d v)
    {
    	this.X = v.X;	
    	this.Y = v.Y;	
    }
}
