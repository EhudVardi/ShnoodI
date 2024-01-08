package shnoodI.Common.GameObjects;

import java.util.Vector;



public class Player
{
    public String Name ;
    public int Score ;
    public int Color ;
    public Vector<Ball> OwnedBalls ;

    public Player(String Name, int Score, int Color, Vector<Ball> OwnedBalls)
    {
        this.Name = Name;
        this.Score = Score;
        this.Color = Color;
        this.OwnedBalls = OwnedBalls;
    }
    
    public String getPlayerScoreText()
    {
    	return this.Name +" "+ this.Score;
    }
}