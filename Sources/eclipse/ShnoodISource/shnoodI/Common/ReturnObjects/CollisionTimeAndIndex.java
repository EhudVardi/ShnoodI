package shnoodI.Common.ReturnObjects;


public class CollisionTimeAndIndex {
	public double TTC;
	public int CollideWith;
	
	public CollisionTimeAndIndex()
	{
		this.TTC = Integer.MAX_VALUE;
		this.CollideWith = -1;
		
	}
}
