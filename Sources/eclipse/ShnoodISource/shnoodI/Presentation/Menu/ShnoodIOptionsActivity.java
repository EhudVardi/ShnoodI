package shnoodI.Presentation.Menu;

import shnoodI.Common.ShnoodIOptions;
import shnoodI.Common.GameEnums.GameMode;
import shnoodI.Presentation.R;
import shnoodI.Presentation.ShnoodIActivity;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.TextView;

public class ShnoodIOptionsActivity extends ShnoodIActivity {
    /** Called when the activity is first created. */
   
	public SeekBar mSeekBar_RackSize;
	public TextView mTextView_RackSizeValue;
	
	public SeekBar mSeekBar_BallSize;
	public TextView mTextView_BallSizeValue;
	
	public EditText mEditText_P1Name;
	public EditText mEditText_P2Name;
	
	public SeekBar mSeekBar_SoundVolume;
	public TextView mTextView_SoundVolumeValue;
	
	public CheckBox mCheckbox_ShowBallPoints;
	
	public RadioButton mRadioButton_GameMode_Single;
	public RadioButton mRadioButton_GameMode_Multi;
	
	ShnoodIOptions mOptions;
	
	@Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.options);      
            
        
        this.mSeekBar_RackSize = (SeekBar)findViewById(R.id.seekBar_RackSize); 
        this.mTextView_RackSizeValue = (TextView)findViewById(R.id.TextView_RackSizeValue);
        this.mSeekBar_BallSize = (SeekBar)findViewById(R.id.SeekBar_BallSize); 
        this.mTextView_BallSizeValue = (TextView)findViewById(R.id.TextView_BallSizeValue);
        this.mEditText_P1Name = (EditText)findViewById(R.id.EditText_P1Name);
        this.mEditText_P2Name = (EditText)findViewById(R.id.EditText_P2Name); 
        this.mSeekBar_SoundVolume = (SeekBar)findViewById(R.id.seekBar_SoundsVolume); 
        this.mTextView_SoundVolumeValue = (TextView)findViewById(R.id.TextView_SoundsVolumeValue); 
        this.mCheckbox_ShowBallPoints = (CheckBox)findViewById(R.id.checkbox_ShowBallPoints); 
        this.mRadioButton_GameMode_Single = (RadioButton)findViewById(R.id.radioButton_singlePlayer); 
        this.mRadioButton_GameMode_Multi = (RadioButton)findViewById(R.id.radioButton_multiPlayer); 
        		
        
        this.mSeekBar_RackSize.setMax(8);
        this.mSeekBar_BallSize.setMax(20);
        this.mEditText_P1Name.setMaxLines(1);
        this.mEditText_P2Name.setMaxLines(1);
        this.mSeekBar_SoundVolume.setMax(100);
        
        
        this.mSeekBar_RackSize.setOnSeekBarChangeListener(new OnSeekBarChangeListener1(this.mTextView_RackSizeValue));
        this.mSeekBar_BallSize.setOnSeekBarChangeListener(new OnSeekBarChangeListener1(this.mTextView_BallSizeValue));
        this.mSeekBar_SoundVolume.setOnSeekBarChangeListener(new OnSeekBarChangeListener2(this.mTextView_SoundVolumeValue));
		
        
        mOptions = new ShnoodIOptions(this);
        mOptions.ReadOptions();
        
        this.mSeekBar_RackSize.setProgress(mOptions.rackSize);
        this.mSeekBar_BallSize.setProgress(mOptions.ballSize);
        this.mEditText_P1Name.setText(mOptions.P1Name);
        this.mEditText_P2Name.setText(mOptions.P2Name);
        this.mSeekBar_SoundVolume.setProgress(mOptions.SoundsVolume);
        this.mCheckbox_ShowBallPoints.setChecked(mOptions.ShowBallPoints);
        if (mOptions.SelectedGameMode == GameMode.Single)
        {
        	this.mRadioButton_GameMode_Single.setChecked(true);
        	this.mRadioButton_GameMode_Multi.setChecked(false); 
        }
        else
        {
        	this.mRadioButton_GameMode_Single.setChecked(false);
        	this.mRadioButton_GameMode_Multi.setChecked(true); 
        }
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
    	mOptions.SoundsVolume = this.mSeekBar_SoundVolume.getProgress();
    	mOptions.ShowBallPoints = this.mCheckbox_ShowBallPoints.isChecked();
    	if (this.mRadioButton_GameMode_Single.isChecked()) mOptions.SelectedGameMode = GameMode.Single;
    	else mOptions.SelectedGameMode = GameMode.Multi;
    	
    	mOptions.WriteOptions();
    	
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





	
    private class OnSeekBarChangeListener1 implements SeekBar.OnSeekBarChangeListener {
    	
    	TextView ProgressValueTextView;
    	
    	public OnSeekBarChangeListener1(TextView progressValueTextView)
    	{
    		this.ProgressValueTextView = progressValueTextView;
    	}
    	
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        	ProgressValueTextView.setText(""+progress);
        }

        public void onStartTrackingTouch(SeekBar seekBar) {}

        public void onStopTrackingTouch(SeekBar seekBar) 
        {
        	if (seekBar.getProgress() == 0)
        	{
        		seekBar.setProgress(1);
        	}
        }

    }

    
 private class OnSeekBarChangeListener2 implements SeekBar.OnSeekBarChangeListener {
    	
    	TextView ProgressValueTextView;
    	
    	public OnSeekBarChangeListener2(TextView progressValueTextView)
    	{
    		this.ProgressValueTextView = progressValueTextView;
    	}
    	
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        	if (progress == 0)
        	{
        		ProgressValueTextView.setText("Mute");
        	}
        	else
        	{
        		ProgressValueTextView.setText(""+progress+"%");
        	}
        }

        public void onStartTrackingTouch(SeekBar seekBar) {}

        public void onStopTrackingTouch(SeekBar seekBar) 
        {
        }

    }
}