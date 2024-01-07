package shnoodI.Menu;

import shnoodI.Common.ShnoodiOptions;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnCreateContextMenuListener;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;

public class Options extends Activity {
    /** Called when the activity is first created. */
   
	public SeekBar mSeekBar_RackSize;
	public SeekBar mSeekBar_BallSize;
	public EditText mEditText_P1Name;
	public EditText mEditText_P2Name;
	public CheckBox mCheckBox_PlaySounds;
	
	ShnoodiOptions mOptions;
	
	@Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.options2);      
            
        
        this.mSeekBar_RackSize = (SeekBar)findViewById(R.id.seekBar_RackSize); this.mSeekBar_RackSize.setMax(8);
        this.mSeekBar_BallSize = (SeekBar)findViewById(R.id.SeekBar_BallSize); this.mSeekBar_BallSize.setMax(20);
        this.mEditText_P1Name = (EditText)findViewById(R.id.EditText_P1Name); this.mEditText_P1Name.setMaxLines(1);
        this.mEditText_P2Name = (EditText)findViewById(R.id.EditText_P2Name); this.mEditText_P2Name.setMaxLines(1);
        this.mCheckBox_PlaySounds = (CheckBox)findViewById(R.id.checkBox_PlaySounds); 
        
        mOptions = new ShnoodiOptions();
        mOptions.ReadOptions(this);
        
        this.mSeekBar_RackSize.setProgress(mOptions.rackSize);
        this.mSeekBar_BallSize.setProgress(mOptions.ballSize);
        this.mEditText_P1Name.setText(mOptions.P1Name);
        this.mEditText_P2Name.setText(mOptions.P2Name);
        this.mCheckBox_PlaySounds.setChecked(mOptions.PlaySounds);
        
    }
    
    
    @Override
    public void onBackPressed() {

//    	mOptions = new ShnoodiOptions(
//    			this.mSeekBar_RackSize.getProgress(),
//    			this.mSeekBar_BallSize.getProgress(),
//    			this.mEditText_P1Name.getText().toString(),
//    			this.mEditText_P2Name.getText().toString()
//    			);
    	
    	mOptions.rackSize = this.mSeekBar_RackSize.getProgress();
    	mOptions.ballSize = this.mSeekBar_BallSize.getProgress();
    	mOptions.P1Name = this.mEditText_P1Name.getText().toString();
    	mOptions.P2Name = this.mEditText_P2Name.getText().toString();
    	mOptions.PlaySounds = this.mCheckBox_PlaySounds.isChecked();
    	
    	mOptions.WriteOptions(this);
    	
    	setResult(RESULT_OK);
    	finish();
    	
    	
//    	Intent intent=new Intent();
//    	
//    	intent.putExtra("RackSize", this.mSeekBar_RackSize.getProgress());
//    	intent.putExtra("BallSize", this.mSeekBar_BallSize.getProgress());
//        
//    	intent.putExtra("P1Name", this.mEditText_P1Name.getText().toString());
//    	intent.putExtra("P2Name", this.mEditText_P2Name.getText().toString());
//        
//        setResult(RESULT_OK, intent);
//        finish();
    	
    }





	
    
	
	
}