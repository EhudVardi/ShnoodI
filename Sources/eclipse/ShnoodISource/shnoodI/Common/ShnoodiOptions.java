package shnoodI.Common;

import shnoodI.Common.GameEnums.GameMode;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

public class ShnoodIOptions {
	
	public int rackSize; 
	public int ballSize;
	public String P1Name;
	public String P2Name;
	public int SoundsVolume;
	public Boolean ShowBallPoints;
	public GameMode SelectedGameMode;
	    
	public static int defaultRackSize = 4;
	public static int defaultBallSize = 14;
	public static String defaultP1Name = "player 1";
	public static String defaultP2Name = "player 2";
	public static int defaultSoundsVolume = 70;
	public static Boolean defaultShowBallPoints = true;
	public static GameMode defaultGameMode = GameMode.Single;
	
	public static String FILE_NAME = "GameOptions";
	
	
	public Activity activityContextObject;
	
	
    public ShnoodIOptions(Activity activityContextObject, int rackSize, int ballSize, String P1Name, String P2Name, int SoundsVolume, Boolean ShowBallPoints, GameMode gameMode)
    {
    	this.activityContextObject = activityContextObject;	
    	
    	this.rackSize = rackSize;
    	this.ballSize = ballSize;
    	this.P1Name = P1Name;
    	this.P2Name = P2Name;
    	this.SoundsVolume = SoundsVolume;
    	this.ShowBallPoints = ShowBallPoints;
    	this.SelectedGameMode = gameMode;
    }
    
    public ShnoodIOptions(Activity activityContextObject)
    {
    	this.activityContextObject = activityContextObject;	
    	
    	RestoreDefaults();
    }

	public void RestoreDefaults() {
		this.rackSize = defaultRackSize;
    	this.ballSize = defaultBallSize;
    	this.P1Name = defaultP1Name;
    	this.P2Name = defaultP2Name;
    	this.SoundsVolume = defaultSoundsVolume;
    	this.ShowBallPoints = defaultShowBallPoints;
    	this.SelectedGameMode = defaultGameMode;
	}
    
    
    
    public void WriteOptions() {
		SharedPreferences.Editor ed = activityContextObject.getSharedPreferences(ShnoodIOptions.FILE_NAME, Context.MODE_WORLD_WRITEABLE).edit();
		
        ed.putInt("RackSize", this.rackSize);
        ed.putInt("BallSize", this.ballSize);
        ed.putString("P1Name", this.P1Name);
        ed.putString("P2Name", this.P2Name);
        ed.putInt("SoundsVolume", this.SoundsVolume);
        ed.putBoolean("ShowBallPoints", this.ShowBallPoints);
        ed.putInt("SelectedGameMode", this.SelectedGameMode.ordinal());
        ed.commit();
	}
    
    
    public void ReadOptions()
    {
    	SharedPreferences mPrefs = activityContextObject.getSharedPreferences(ShnoodIOptions.FILE_NAME, Context.MODE_WORLD_READABLE);
    	
    	this.rackSize = mPrefs.getInt("RackSize", defaultRackSize);
    	this.ballSize = mPrefs.getInt("BallSize", defaultBallSize);
    	this.P1Name = mPrefs.getString("P1Name", defaultP1Name);
    	this.P2Name = mPrefs.getString("P2Name", defaultP2Name);
    	this.SoundsVolume = mPrefs.getInt("SoundsVolume", defaultSoundsVolume);
    	this.ShowBallPoints = mPrefs.getBoolean("ShowBallPoints", defaultShowBallPoints);
    	this.SelectedGameMode = GameMode.values()[mPrefs.getInt("SelectedGameMode", defaultGameMode.ordinal())];
	}
    
    
    
}
