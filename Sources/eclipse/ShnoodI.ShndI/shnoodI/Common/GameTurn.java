package shnoodI.Common;

import java.util.Iterator;
import java.util.Queue;


public class GameTurn 
{
    public Queue<Player> turn;

    public GameTurn(Queue<Player> players)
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

}
