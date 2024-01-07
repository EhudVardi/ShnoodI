package shnoodI.Common;

import java.util.Vector;


public class PlayerSingle extends Player
{

	public PlayerSingle(String Name, int Score, int Color) {
		super(Name, Score, Color, null);
		
		
	}
    
	
	
	public int getScore(Player[] subPlayers) {
		int Score = 0;
		for (int i = 0; i < subPlayers.length; i++) {
			Score += subPlayers[i].Score;
		}
		return Score;
	}
}