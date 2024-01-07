package shnoodI.ShndI;

import java.util.Vector;

public class Player
{
    public String Name ;
    public int Score ;
    public int Color ;
    public Vector<BallData> OwnedBalls ;

    public Player(String Name, int Score, int Color, Vector<BallData> OwnedBalls)
    {
        this.Name = Name;
        this.Score = Score;
        this.Color = Color;
        this.OwnedBalls = OwnedBalls;
    }
}