package shnoodI.Common;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

public class ShnoodiOptions {
	
	public int rackSize; 
	public int ballSize;
	public String P1Name;
	public String P2Name;
	public int SoundsVolume;
	public Boolean ShowBallPoints;
	    
	public static int defaultRackSize = 4;
	public static int defaultBallSize = 14;
	public static String defaultP1Name = "player 1";
	public static String defaultP2Name = "player 2";
	public static int defaultSoundsVolume = 70;
	public static Boolean defaultShowBallPoints = true;
    
	public static String FILE_NAME = "GameOptions";
	
    public ShnoodiOptions(int rackSize, int ballSize, String P1Name, String P2Name, int SoundsVolume, Boolean ShowBallPoints)
    {
    	this.rackSize = rackSize;
    	this.ballSize = ballSize;
    	this.P1Name = P1Name;
    	this.P2Name = P2Name;
    	this.SoundsVolume = SoundsVolume;
    	this.ShowBallPoints = ShowBallPoints;
    }
    
    public ShnoodiOptions()
    {
    	RestoreDefaults();
    }

	public void RestoreDefaults() {
		this.rackSize = defaultRackSize;
    	this.ballSize = defaultBallSize;
    	this.P1Name = defaultP1Name;
    	this.P2Name = defaultP2Name;
    	this.SoundsVolume = defaultSoundsVolume;
    	this.ShowBallPoints = defaultShowBallPoints;
    	
	}
    
    
    
//    public void WriteOptions(Activity activity, int rackSize, int ballSize, String P1Name, String P2Name) {
//		SharedPreferences.Editor ed = activity.getSharedPreferences(this.FILE_NAME, Context.MODE_WORLD_WRITEABLE).edit();
//		
//        ed.putInt("RackSize", rackSize);
//        ed.putInt("BallSize", ballSize);
//        ed.putString("P1Name", P1Name);
//        ed.putString("P2Name", P2Name);
//        
//        ed.commit();
//	}
    
    
    public void WriteOptions(Activity activity) {
		SharedPreferences.Editor ed = activity.getSharedPreferences(ShnoodiOptions.FILE_NAME, Context.MODE_WORLD_WRITEABLE).edit();
		
        ed.putInt("RackSize", this.rackSize);
        ed.putInt("BallSize", this.ballSize);
        ed.putString("P1Name", this.P1Name);
        ed.putString("P2Name", this.P2Name);
        ed.putInt("SoundsVolume", this.SoundsVolume);
        ed.putBoolean("ShowBallPoints", this.ShowBallPoints);
        
        ed.commit();
	}
    
    
    public void ReadOptions(Activity activity)
    {
    	SharedPreferences mPrefs = activity.getSharedPreferences(ShnoodiOptions.FILE_NAME, Context.MODE_WORLD_READABLE);
    	
    	this.rackSize = mPrefs.getInt("RackSize", defaultRackSize);
    	this.ballSize = mPrefs.getInt("BallSize", defaultBallSize);
    	this.P1Name = mPrefs.getString("P1Name", defaultP1Name);
    	this.P2Name = mPrefs.getString("P2Name", defaultP2Name);
    	this.SoundsVolume = mPrefs.getInt("SoundsVolume", defaultSoundsVolume);
    	this.ShowBallPoints = mPrefs.getBoolean("ShowBallPoints", defaultShowBallPoints);
    	
	}
    
    
    
}
