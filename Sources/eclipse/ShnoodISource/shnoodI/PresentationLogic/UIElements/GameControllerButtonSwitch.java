package shnoodI.PresentationLogic.UIElements;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.Geometry.vector2d;
import shnoodI.PresentationLogic.GLES.ShnoodIHandlerGLES;
import shnoodI.PresentationLogic.GLES.Texture;
import android.graphics.Color;


public class GameControllerButtonSwitch extends GameControllerButtonCircle {

	public Queue<SwitchState> switchStateQueue;
	
	
	public GameControllerButtonSwitch(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, float Radious, 
			Vector<String> switchStates)
	{
		super(parentController ,Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious);
		
		switchStateQueue = new LinkedList<SwitchState>();
		
		for (int i = 0; i < switchStates.size(); i++) {
			
			switchStateQueue.add(new SwitchState(i + 1, switchStates.get(i)));
		}
	}
	
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) 
	{ 
		String text = current().name;
		GLESHandler.drawGLESQuad(gl, (float)this.Location.X, (float)this.Location.Y, this.Radious * 2, this.Radious * 2, this.Direction, this.getCurrentButtonColor(), this.Texture);
		GLESHandler.drawGLESText(gl, (int)(this.Location.X + this.Radious + (float)GLESHandler.getFontTextWidth(text) / 2f), (int)(this.Location.Y - (float)GLESHandler.getFontTextHeight() / 2f), text, 1.0f, Color.BLACK);
	}
	


	public SwitchState nextState() {
		SwitchState p = switchStateQueue.poll();
		switchStateQueue.add(p);
		return current();
	}


	public SwitchState current() {
		return switchStateQueue.peek();
	}
	
	public int getIndex()
	{
		return current().index;
	}
	
	public void setIndex(int newIndex)
	{
		Iterator<SwitchState> iterator = switchStateQueue.iterator();
		while (iterator.hasNext()) {
			SwitchState next = (SwitchState)iterator.next();
			if (next.index == newIndex) 
			{
				break;
			}
		}
	}
	
	@Override
	protected synchronized void fireEvent_ReleaseButton() {
		nextState();
		super.fireEvent_ReleaseButton();
	}
	
	
	@Override
	public int getCurrentButtonColor() {
		//get average color
		float Position = (float)current().index /  (float)switchStateQueue.size();
				return Color.rgb((int)((float)Color.red(PressedColor) * Position + (float)Color.red(ReleasedColor) * (1f- Position)),
								 (int)(((float)Color.green(PressedColor) * Position + (float)Color.green(ReleasedColor) * (1f- Position))),
								 (int)(((float)Color.blue(PressedColor) * Position + (float)Color.blue(ReleasedColor) * (1f- Position)))
								);
	}
	
	
	public class SwitchState{
		public int index;
		public String name;
		
		public SwitchState(int index, String name)
		{
			this.index = index;
			this.name = name;
		}
	}
}


