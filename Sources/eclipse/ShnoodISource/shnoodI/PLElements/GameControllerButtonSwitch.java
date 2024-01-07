package shnoodI.PLElements;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import android.graphics.Color;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;


public class GameControllerButtonSwitch extends GameControllerButton {

	public Queue<switchState> switchStateQueue;
	
	
	public GameControllerButtonSwitch(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, float Radious, 
			Vector<String> switchStates)
	{
		super(parentController ,Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		
		switchStateQueue = new LinkedList<switchState>();
		
		for (int i = 0; i < switchStates.size(); i++) {
			
			switchStateQueue.add(new switchState(i, switchStates.get(i)));
		}
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		String text = Current().name;
		GLESHandler.drawGLESQuad(gl, (float)this.Location.X, (float)this.Location.Y, this.Radious * 2, this.Radious * 2, this.Direction, this.getCurrentButtonColor(), this.Texture);
		GLESHandler.drawGLESText(gl, (int)(this.Location.X + this.Radious + (float)GLESHandler.getFontTextWidth(text) / 2f), (int)(this.Location.Y - (float)GLESHandler.getFontTextHeight() / 2f), text, 1.0f, Color.BLACK);
	}
	


	public switchState nextState() {
		switchState p = switchStateQueue.poll();
		switchStateQueue.add(p);
		return Current();
	}


	private switchState Current() {
		return switchStateQueue.peek();
	}
	
	
	@Override
	protected synchronized void fireEvent_ReleaseButton() {
		nextState();
	}
	
	
	@Override
	public int getCurrentButtonColor() {
		//get average color
		float Position = (float)Current().index /  (float)switchStateQueue.size();
				return Color.rgb((int)((float)Color.red(PressedColor) * Position + (float)Color.red(ReleasedColor) * (1f- Position)),
								 (int)(((float)Color.green(PressedColor) * Position + (float)Color.green(ReleasedColor) * (1f- Position))),
								 (int)(((float)Color.blue(PressedColor) * Position + (float)Color.blue(ReleasedColor) * (1f- Position)))
								);
	}
	
	
	public class switchState{
		public int index;
		public String name;
		
		public switchState(int index, String name)
		{
			this.index = index;
			this.name = name;
		}
	}
}


