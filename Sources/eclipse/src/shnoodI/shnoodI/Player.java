package shnoodI;

import java.util.Vector;

import android.R.string;

public class Player
{
    public string Name ;
    public int Score ;
    public Color Color ;
    public Vector<BallData> OwnedBalls ;

    public Player(string Name, int Score, Color Color, Vector<BallData> OwnedBalls)
    {
        this.Name = Name;
        this.Score = Score;
        this.Color = Color;
        this.OwnedBalls = OwnedBalls;
    }
}