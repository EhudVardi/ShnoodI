package shnoodI.Common;


public class Collision
{
	public int closestHitBallIndex, hitWithBallWallWalltip, targetIndex;
	public double TTC;
	
	public Collision()
	{
//		closestHitBallIndex = -1;
//		hitWithBallWallWalltip =-1;
//		targetIndex = -1;
//		TTC = 1.0;
		
		TTC = Integer.MAX_VALUE;

		closestHitBallIndex = -1;
		hitWithBallWallWalltip = -1; //ball=0|wall=1|walltip=2
		targetIndex = -1;

	}
}
