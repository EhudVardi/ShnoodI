package shnoodI.Menu;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

public class Menu extends Activity {
	
	Intent mStartGameIntent;
	
	
    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        
        
        
        Button StartGameButton = (Button)findViewById(R.id.StartGame);
        StartGameButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {

        		if (mStartGameIntent == null)
        		{
        			mStartGameIntent = new Intent(Menu.this,shnoodI.ShndI.ShnoodIGLES10Activity.class);
            		
        		}
        		
        		//StartGameIntent.putExtra("RackSize", rackSize);
        		//StartGameIntent.putExtra("BallSize", ballSize);
        		
        		//StartGameIntent.putExtra("P1Name", P1Name);
        		//StartGameIntent.putExtra("P2Name", P2Name);
        		
        		startActivity(mStartGameIntent);
        	}
        });
        
        Button HelpButton = (Button)findViewById(R.id.Help);
        HelpButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent HelpIntent = new Intent(Menu.this,Help.class);
        		startActivity(HelpIntent);
        	}
        });
        
        Button OptionsButton = (Button)findViewById(R.id.Options);
        OptionsButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent OptionsIntent = new Intent(Menu.this,Options.class);
        		OptionsIntent.putExtra("ComingFrom", "Activity 1");
        		final int result=1;
        		startActivityForResult(OptionsIntent, result);
        		
        		//startActivity(OptionsIntent);
        	}
        });
        
        Button CreditsButton = (Button)findViewById(R.id.Credits);
        CreditsButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent CreditsIntent= new Intent(Menu.this,Credits.class);
        		startActivity(CreditsIntent);
        	}
        });
    }
    
    
    
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    	
    	super.onActivityResult(requestCode, resultCode, data);
    	
    	
    	
    	
    	//read returned result
    	//this.rackSize = data.getIntExtra("RackSize", -1);
    	//this.ballSize = data.getIntExtra("BallSize", -1);
    	
    	//this.P1Name = data.getStringExtra("P1Name");
    	//this.P2Name = data.getStringExtra("P2Name");
    	
    	
    	//fix default/bad settings input
    	//if (this.rackSize < 1) this.rackSize = 4;
    	//if (this.ballSize < 1) this.ballSize = 13;
    	//if (this.P1Name == "") this.P1Name = "Player 1";
    	//if (this.P2Name == "") this.P2Name = "Player 2";
        
    
    	
    	//SharedPreferences mPrefs = this.getSharedPreferences("GameOptions", MODE_WORLD_READABLE);
        //int mCurViewMode = mPrefs.getInt("view_mode", -1);

        //mCurViewMode = mCurViewMode + 1;
    }
}



