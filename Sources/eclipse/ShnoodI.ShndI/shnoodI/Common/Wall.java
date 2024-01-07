package shnoodI.Common;


public class Wall
{
    public vector2d P1 ;
    public vector2d P2 ;
    public int color ;

    public Wall(vector2d P1, vector2d P2, int color)
    {
        this.P1 = P1;
        this.P2 = P2;
        this.color = color;
    }

}