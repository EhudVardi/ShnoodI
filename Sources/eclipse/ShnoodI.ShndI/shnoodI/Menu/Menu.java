package shnoodI.Menu;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

public class Menu extends Activity {
	
	//Intent mStartGameIntent;
	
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
        
//        DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
//            public void onClick(DialogInterface dialog, int which) {
//                switch (which){
//                case DialogInterface.BUTTON_POSITIVE:
//                    //Yes button clicked
//                    
//                	break;
//
//                case DialogInterface.BUTTON_NEGATIVE:
//                	//No button clicked
//                	dialog.dismiss();
//                    break;
//                }
//            }
//        };
//
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setMessage("Are you sure?").setPositiveButton("Yes", dialogClickListener)
//            .setNegativeButton("No", dialogClickListener).show();

        
        //setResumeVisibility();
        
        mResumeGameButton.setOnClickListener(new OnClickListener1(this));
//        mResumeGameButton.setOnClickListener(new OnClickListener() {
//        	
//        	public void onClick(View v) {
//        		
//        		finish();
//        		
////        		if (mStartGameIntent == null)
////        		{
////        			//shouldnt happend since the button should be invisible 
////        			//mStartGameIntent = new Intent(Menu.this,shnoodI.ShndI.ShnoodIGLES10Activity.class);
////            		startActivity(mStartGameIntent);
////        		}
////        		else
////        		{
////        			startActivity(mStartGameIntent);
////        		}
//        	}
//        });
        
        mStartGameButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {

        		Intent StartGameIntent = new Intent(Menu.this,shnoodI.ShndI.ShnoodIGLES10Activity.class);
        		//StartGameIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        		startActivity(StartGameIntent);
//        		final int request=1;
//        		startActivityForResult(StartGameIntent, request);
        		
        		
        		
        		//StartGameIntent.putExtra("RackSize", rackSize);
        		//StartGameIntent.putExtra("BallSize", ballSize);
        		
        		//StartGameIntent.putExtra("P1Name", P1Name);
        		//StartGameIntent.putExtra("P2Name", P2Name);
        		
        		
//        		Intent OptionsIntent = new Intent(Menu.this,shnoodI.ShndI.ShnoodIGLES10Activity.class);
//        		//OptionsIntent.putExtra("ComingFrom", "Activity 1");
//        		final int request=1;
//        		startActivityForResult(OptionsIntent, request);
        		
        	}
        });
        
        mHelpButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent HelpIntent = new Intent(Menu.this,Help.class);
        		startActivity(HelpIntent);
        	}
        });
        
        mOptionsButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent OptionsIntent = new Intent(Menu.this,Options.class);
        		startActivity(OptionsIntent);
//        		OptionsIntent.putExtra("ComingFrom", "Activity 1");
//        		final int result=1;
//        		startActivityForResult(OptionsIntent, result);
//        		
        		
        		
        		
        	}
        });
        
        mCreditsButton.setOnClickListener(new OnClickListener() {
        	
        	public void onClick(View v) {
        		Intent CreditsIntent= new Intent(Menu.this,Credits.class);
        		startActivity(CreditsIntent);
        	}
        });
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
    
    
    @Override
    protected void onResume() {
    	
    	super.onResume();
    	
    	//setResumeVisibility();
    }
    
    @Override
    protected void onPause() {
    	// TODO Auto-generated method stub
    	super.onPause();
    }
    
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//    	
//    	super.onActivityResult(requestCode, resultCode, data);
//    	//read returned result
//    	//this.rackSize = data.getIntExtra("RackSize", -1);
//    	//this.ballSize = data.getIntExtra("BallSize", -1);
//    	
//    	//this.P1Name = data.getStringExtra("P1Name");
//    	//this.P2Name = data.getStringExtra("P2Name");
//    	
//    	//fix default/bad settings input
//    	//if (this.rackSize < 1) this.rackSize = 4;
//    	//if (this.ballSize < 1) this.ballSize = 13;
//    	//if (this.P1Name == "") this.P1Name = "Player 1";
//    	//if (this.P2Name == "") this.P2Name = "Player 2";
//        
//    	//SharedPreferences mPrefs = this.getSharedPreferences("GameOptions", MODE_WORLD_READABLE);
//        //int mCurViewMode = mPrefs.getInt("view_mode", -1);
//        //mCurViewMode = mCurViewMode + 1;
//    }


    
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



//on click listener template
//class OnClickListener1 implements OnClickListener
//{
//
//	public void onClick(View v) {
//		// TODO Auto-generated method stub
//		
//	}
//	
//}




