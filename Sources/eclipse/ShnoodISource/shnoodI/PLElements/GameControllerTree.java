package shnoodI.PLElements;

import java.util.EventObject;
import java.util.Vector;

import javax.microedition.khronos.opengles.GL10;

import shnoodI.Common.vector2d;
import shnoodI.GLES.ShnoodIHandlerGLES;
import shnoodI.GLES.Texture;
import shnoodI.Interfaces.EventClassElementToTree;
import shnoodI.Interfaces.IDrawMyself;
import shnoodI.Interfaces.IEventListenerPressButton;
import shnoodI.Interfaces.IEventListenerPressingButton;
import shnoodI.Interfaces.IEventListenerReleaseButton;
import shnoodI.Interfaces.IEventListenerSetAsActiveElement;
import android.view.MotionEvent;


public class GameControllerTree extends GameControllerButton implements IEventListenerSetAsActiveElement, IDrawMyself{

	private UILayer current;

	private GameControllerButton backButton;
	
	public GameControllerTree(GameController parentController, Texture Texture, vector2d Location, float Direction, Boolean isInteractive, int PressedColor, int ReleasedColor, long pressMinimunTime, float Radious, ShnoodIHandlerGLES GLESHandler) {
		super(parentController, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious);

		current = this;
		this.children = new Vector<UILayer>();
		this.backButton = new GameControllerButtonText(this, Texture, Location, Direction, isInteractive, PressedColor, ReleasedColor, pressMinimunTime, Radious, "Back", GLESHandler);
		backButton.addEventListenerReleaseButton(new IEventListener_backButton(this));
	}

	
	public void SetElementAsActiveElement(UILayer element)
	{
		current = element;
	}

	public UIElementNode GetActiveElement()
	{
		return current;
	}

	public void AddChildElement(UILayer childElement)
	{
		super.AddChildElement(childElement);
		childElement.addEventListener_SetAsActiveElement(this);
	}
	
	public void GoBack()
	{
		if (current.parent != null)
		{
			SetElementAsActiveElement(current.parent);
		}
	}
	
	
	public synchronized vector2d touchInput(MotionEvent e, vector2d touchPointAtNormalAxisAlign) {
		backButton.touchInput(e, touchPointAtNormalAxisAlign);
		for (UIElementNode element : current.children) {
			((GameController)element).touchInput(e, touchPointAtNormalAxisAlign);
		}
		
		return null;
		
	}
	
	public void draw(GL10 gl, ShnoodIHandlerGLES GLESHandler) {
		backButton.draw(gl, GLESHandler);
		for (UIElementNode element : current.children) {
			element.draw(gl, GLESHandler);
		}
	}

	
	
	
	
	
	public void handleSetElementAsActive(EventObject e) {
		
		SetElementAsActiveElement(((EventClassElementToTree)e).element);
	}

	
}




class IEventListener_backButton implements IEventListenerPressButton, IEventListenerPressingButton, IEventListenerReleaseButton
{

	GameControllerTree contextTreeController;
	
	public IEventListener_backButton(GameControllerTree contextTreeController)
	{
		this.contextTreeController = contextTreeController;
	}


	public void handlePressButton(EventObject e) {

	}

	public void handlePressingButton(EventObject e) {

	}

	public void handleReleaseButton(EventObject e) 
	{
		contextTreeController.GoBack();
	}

}
