package shnoodI.Common.GameObjects;

import shnoodI.Common.Geometry.vector2d;



public class Pot
{
    public vector2d Location ;
    public double Direction ;
    public double Radious ;
    public int Color; 
    
    
    public Pot(vector2d Location, double Direction, double Radious, int Color)
    {
    	this.Location = Location;
    	this.Direction = Direction;
    	this.Radious = Radious;
    	this.Color = Color;
    	
    }
    
    public Pot()
    {
    	
    }
}
