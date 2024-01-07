package shnoodI.Common;

import java.util.Iterator;
import java.util.Queue;


public class GamePlayerQueue 
{
    public Queue<Player> turn;

    public GamePlayerQueue(Queue<Player> players)
    {
        turn = players;
    }

    public Player Next()
    {
        Player p = turn.poll();
        turn.add(p);
        return Current();
    }

    public Player Current()
    {
        return turn.peek();
    }

    public int Count()
    {
        return turn.size();
    }

    public Player GetWinner()
    {
    	int highestScore = Integer.MIN_VALUE;
    	Iterator<Player> a = this.turn.iterator();
    	Player Winner = null;
    	while (a.hasNext())
    	{
    		Player p = a.next();
        	if (p.Score > highestScore)
        	{
    			highestScore = p.Score;
    			Winner = p;
        	}
    	}
    	
    
        return Winner;
    }

    public Player[] getPlayersAsArray() {
		Player[] Players = new Player[this.turn.size()];
    	this.turn.toArray(Players);
		return Players;
	}
    
    public String[] getGamePlayersScore()
    {
    	
    	
    	Player[] players = this.getPlayersAsArray();
		
    	String[] scoreStrings = new String[players.length];
		for (int i=0; i< players.length ; i++)
		{
			scoreStrings[i] = players[i].getPlayerScoreText();
		}
		
		return scoreStrings;
    
    }
    
}
