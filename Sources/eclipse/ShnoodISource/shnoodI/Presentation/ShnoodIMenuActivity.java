package shnoodI.Presentation;

import shnoodI.Presentation.R;
import shnoodI.Presentation.R.id;
import shnoodI.Presentation.R.layout;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

public class ShnoodIMenuActivity extends ShnoodIActivity {
	
	Button mResumeGameButton; 
    Button mStartGameButton; 
    Button mHelpButton; 
    Button mOptionsButton; 
    Button mCreditsButton;
    
    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        
        
        mResumeGameButton = (Button)findViewById(R.id.ResumeGame);
        mStartGameButton = (Button)findViewById(R.id.StartGame);
        mHelpButton = (Button)findViewById(R.id.Help);
        mOptionsButton = (Button)findViewById(R.id.Options);
        mCreditsButton = (Button)findViewById(R.id.Credits);
        
        
        setResumeVisibility();
        
        
        mResumeGameButton.setOnClickListener(new OnClickListener1(this));
        
        mStartGameButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {

        		Intent StartGameIntent = new Intent(ShnoodIMenuActivity.this,shnoodI.Presentation.ShnoodIGLES10Activity.class);
        		startActivity(StartGameIntent);
        	}
        });
        
        mHelpButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent HelpIntent = new Intent(ShnoodIMenuActivity.this,ShnoodIHelpActivity.class);
        		startActivity(HelpIntent);
        	}
        });
        
        mOptionsButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent OptionsIntent = new Intent(ShnoodIMenuActivity.this,ShnoodIOptionsActivity.class);
        		startActivity(OptionsIntent);
        	}
        });
        
        mCreditsButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent CreditsIntent= new Intent(ShnoodIMenuActivity.this,ShnoodICreditsActivity.class);
        		startActivity(CreditsIntent);
        	}
        });
    }

    @Override
    protected void onPause() {
    	super.onPause();
    }
    
    @Override
    protected void onResume() {
    	super.onResume();
    }
    
  
 
	private void setResumeVisibility() {
		Boolean isInGameMenu = this.getIntent().getBooleanExtra("isInGameMenu", false);
		if (isInGameMenu)
        {
        	//VISIBLE, INVISIBLE, or GONE.
        	mResumeGameButton.setVisibility(Button.VISIBLE);
            mStartGameButton.setVisibility(Button.INVISIBLE);
            mHelpButton.setVisibility(Button.INVISIBLE);
            mOptionsButton.setVisibility(Button.INVISIBLE);
            mCreditsButton.setVisibility(Button.INVISIBLE);
        }
        else
        {
        	mResumeGameButton.setVisibility(Button.INVISIBLE);
            mStartGameButton.setVisibility(Button.VISIBLE);
            mHelpButton.setVisibility(Button.VISIBLE);
            mOptionsButton.setVisibility(Button.VISIBLE);
            mCreditsButton.setVisibility(Button.VISIBLE);
        }
	}
    
    
    public class OnClickListener1 implements OnClickListener
    {
    	Activity activity;
    	
    	public OnClickListener1() { }
    	
    	public OnClickListener1(Activity activity)
    	{
    		this.activity = activity;
    	}
    	

		public void onClick(View v) 
		{
			activity.finish();
		}
    	
    }

}




