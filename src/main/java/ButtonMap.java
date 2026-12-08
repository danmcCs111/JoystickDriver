import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import com.studiohartman.jamepad.ControllerManager;
import com.studiohartman.jamepad.ControllerAxis;
import com.studiohartman.jamepad.ControllerButton;
import com.studiohartman.jamepad.ControllerIndex;
import com.studiohartman.jamepad.ControllerUnpluggedException;

public class ButtonMap 
{
	private static final ControllerButton []
		controllerButtons = new ControllerButton []
		{
			ControllerButton.A,
			ControllerButton.B,
			ControllerButton.X,
			ControllerButton.Y,
			ControllerButton.START,
			ControllerButton.BACK,
			ControllerButton.LEFTBUMPER,
			ControllerButton.RIGHTBUMPER,
			ControllerButton.LEFTSTICK,
			ControllerButton.RIGHTSTICK,
			ControllerButton.DPAD_DOWN,
			ControllerButton.DPAD_LEFT,
			ControllerButton.DPAD_RIGHT,
			ControllerButton.DPAD_UP,
			ControllerButton.GUIDE
		};
	private static final ControllerAxisToButton 
		TOGGLE_MOUSE_SIM = new ControllerAxisToButton(ControllerAxis.TRIGGERRIGHT),
		TOGGLE_MOUSE_SPEED = new ControllerAxisToButton(ControllerAxis.TRIGGERLEFT),
		LEFTX = new ControllerAxisToButton(ControllerAxis.LEFTX),
		LEFTY = new ControllerAxisToButton(ControllerAxis.LEFTY),
		RIGHTX = new ControllerAxisToButton(ControllerAxis.RIGHTX),
		RIGHTY = new ControllerAxisToButton(ControllerAxis.RIGHTY);
	private static final ControllerAxisToButton [] 
		thumbAxis = new ControllerAxisToButton[] 
		{
			LEFTX,
			LEFTY,
			RIGHTX,
			RIGHTY
		},
		triggerAxis = new ControllerAxisToButton[] 
		{
			TOGGLE_MOUSE_SPEED,
			TOGGLE_MOUSE_SIM
		};
	private static final float
		THRESHOLD_HIGH = .75f,
		THRESHOLD_POSITIVE = .25f,
		THRESHOLD_NEGATIVE = -.25f;
	private static final String [] []
			keyCombo = new String [] []
	{
		{
			ControllerButton.START.toString(),
			ControllerButton.LEFTBUMPER.toString()
		},
		{
			ControllerButton.START.toString(),
			ControllerButton.RIGHTBUMPER.toString()
		}
	};
	private static int
		CURSOR_MOVE_AMT_LOW = 3,
		CURSOR_MOVE_AMT_HIGH = 25,
		CURSOR_MOVE_AMT_LOW_2 = 20,
		CURSOR_MOVE_AMT_HIGH_2 = 100,
		COMBO_HAULT_DETECT = 1000,
		MOUSE_SIM_TOGGLE_WAIT = 1000,
		SLEEP_INTERVAL = 25;
	private static boolean 
		mouseMove = false,
		hault = false;
	
	private JoystickConsole
		js;
	public ButtonMap(JoystickConsole js)
	{
		this.js = js;
	}
	
	public ArrayList<ControllerButton> getControllerButtonsJustPressed(ControllerIndex controller)
	{
		ArrayList<ControllerButton> pressedButtons = new ArrayList<ControllerButton>();
		
		for(ControllerButton cb : controllerButtons)
		{
			try {
				if(controller.isButtonJustPressed(cb))
				{
					pressedButtons.add(cb);
				}
			} catch (ControllerUnpluggedException e) {
				e.printStackTrace();
			}
		}
		
		return pressedButtons;
	}
	
	public ArrayList<ControllerButton> getControllerButtonsPressed(ControllerIndex controller)
	{
		ArrayList<ControllerButton> pressedButtons = new ArrayList<ControllerButton>();
		
		for(ControllerButton cb : controllerButtons)
		{
			try {
				if(controller.isButtonPressed(cb))
				{
					pressedButtons.add(cb);
				}
			} catch (ControllerUnpluggedException e) {
				e.printStackTrace();
			}
		}
		
		return pressedButtons;
	}
	
	public boolean isControllerButtonPressed(ControllerButton cb, ControllerIndex controller)
	{
		try {
			return controller.isButtonPressed(cb);
		} catch (ControllerUnpluggedException e) {
			e.printStackTrace();
		}
		return false;
	}
	
	private boolean detectComboPress(ArrayList<ControllerButton> cbs)
	{
		int [] count = new int [keyCombo.length];
		for(ControllerButton cb : cbs)
		{
			for(int i = 0; i < keyCombo.length; i++)
			{
				for(String det : keyCombo[i])
				{
					if(cb.toString().equals(det))
					{
						count[i]++;
					}
				}
			}
		}
		
		for(int i = 0; i < keyCombo.length; i++)
		{
			if(count[i] == keyCombo[i].length)
				return true;
		}
		
		return false;
	}
	
	public boolean getHault()
	{
		return hault;
	}
	public void setHault(boolean isHault)
	{
		hault = isHault;
		this.js.setStatus(hault);
	}
	
	public void startButtonThread(ControllerManager controllers)
	{
		Runnable r = new Runnable()
		{
			@Override
			public void run() 
			{
				boolean 
					mouse1Click = false,
					mouse3Click = false;
				
				while(true) 
				{
					controllers.update();
					ControllerIndex 
						currController = controllers.getControllerIndex(0);
					ArrayList<ControllerButton> 
						cbs = getControllerButtonsJustPressed(currController),
						cbsP = getControllerButtonsPressed(currController);
					
					boolean combo = detectComboPress(cbsP);
					if(combo)
					{
						setHault(!hault);//toggle
						try {
							Thread.sleep(COMBO_HAULT_DETECT);
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
						continue;
					}
					
					if(!hault)
					{
						boolean 
							mouse1ClickCurrent = false,
							mouse3ClickCurrent = false;
						for(ControllerButton cb : cbs)
						{
							if(!mouseMove)
							{
								sendButtonPress(cb.toString());
							}
							else
							{
								switch(cb)
								{
								case DPAD_UP:
									MouseSim.robotKeyPress(KeyEvent.VK_UP);
									break;
								case DPAD_DOWN:
									MouseSim.robotKeyPress(KeyEvent.VK_DOWN);
									break;
								case DPAD_LEFT:
									MouseSim.robotKeyPress(KeyEvent.VK_LEFT);
									break;
								case DPAD_RIGHT:
									MouseSim.robotKeyPress(KeyEvent.VK_RIGHT);
									break;
								case A:
									MouseSim.robotKeyPress(KeyEvent.VK_ENTER);
									break;
								case B:
									MouseSim.robotKeyPress(KeyEvent.VK_ESCAPE);
									break;
								case LEFTSTICK:
									MouseSim.robotKeyPress(KeyEvent.VK_SPACE);
									break;
								case RIGHTSTICK:
									MouseSim.robotKeyPress(KeyEvent.VK_F);
									break;
								case X:
									break;
								case Y:
									break;
									
								default:
									break;
								}
							}
						}
						if(mouseMove)
						{
							if(isControllerButtonPressed(ControllerButton.LEFTBUMPER, currController))
							{
								if(!mouse1Click)
								{
									mouse1Click = true;
									MouseSim.robotCursorPress(InputEvent.getMaskForButton(MouseEvent.BUTTON1));
								}
								mouse1ClickCurrent = true;
								
								mouse3Click = false;
								mouse3ClickCurrent = false;
							}
							else if(isControllerButtonPressed(ControllerButton.RIGHTBUMPER, currController))
							{
								if(!mouse3Click)
								{
									mouse3Click = true;
									MouseSim.robotCursorPress(InputEvent.getMaskForButton(MouseEvent.BUTTON3));
								}
								mouse3ClickCurrent = true;
								
								mouse1Click = false;
								mouse1ClickCurrent = false;
							}
							
							else if(mouse1Click && !mouse1ClickCurrent)//reset if wasn't held.
							{
								mouse1Click = false;
								MouseSim.robotCursorRelease(InputEvent.getMaskForButton(MouseEvent.BUTTON1));
							}
							else if(mouse3Click && !mouse3ClickCurrent)
							{
								mouse3Click = false;
								MouseSim.robotCursorRelease(InputEvent.getMaskForButton(MouseEvent.BUTTON3));
							}
						}
					}
					
					try {
						Thread.sleep(SLEEP_INTERVAL);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			}
		};
		Thread t = new Thread(r);
		t.start();
	}
	
	private boolean checkAboveThresholdLow(float val)
	{
		return (val >= THRESHOLD_POSITIVE || val <= THRESHOLD_NEGATIVE);
	}
	
	private void simulateAxis(ControllerAxisToButton [] thumbstickAxisAndValue, boolean triggerSetting)
	{
		if(mouseMove)
		{
			int 
				cusorMoveAmountX = (Math.abs(LEFTX.val) > THRESHOLD_HIGH) 
					? triggerSetting 
						? CURSOR_MOVE_AMT_HIGH_2 
						: CURSOR_MOVE_AMT_HIGH 
					: triggerSetting 
						? CURSOR_MOVE_AMT_LOW_2 
						: CURSOR_MOVE_AMT_LOW,
				cusorMoveAmountY = (Math.abs(LEFTY.val) > THRESHOLD_HIGH) 
					? triggerSetting 
						? CURSOR_MOVE_AMT_HIGH_2 
						: CURSOR_MOVE_AMT_HIGH 
					: triggerSetting 
						? CURSOR_MOVE_AMT_LOW_2 
						: CURSOR_MOVE_AMT_LOW;
			
			MouseSim.robotCursorMove(
					checkAboveThresholdLow(LEFTX.val) 
						? LEFTX.isPositiveFloat() ? cusorMoveAmountX : -cusorMoveAmountX
						: 0, 
					checkAboveThresholdLow(LEFTY.val)
						? LEFTY.isPositiveFloat() ? -cusorMoveAmountY : cusorMoveAmountY
						: 0
					);
			if(checkAboveThresholdLow(RIGHTY.val))
			{
				MouseSim.robotScrollWheelMove(!RIGHTY.isPositiveFloat());
			}
		}
		
		else
		{
			for(ControllerAxisToButton tAxis : thumbAxis)
			{
				if(checkAboveThresholdLow(tAxis.val))
				{
					sendJoyPress(
						tAxis.getControllerAxis().toString() + " " +
						tAxis.isPositiveFloat()
					);
				}
				tAxis.setPressed(false);
			}
			for(ControllerAxisToButton triAxis : triggerAxis)
			{
				if(checkAboveThresholdLow(triAxis.val))
				{
					sendJoyPress(
						triAxis.getControllerAxis().toString() + " " +
						triAxis.isPositiveFloat()
					);
				}
				triAxis.setPressed(false);
			}
			
			//additional sleep to slowdown sending to outside process.
			try {
				Thread.sleep(SLEEP_INTERVAL);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
	
	public void startAxisToButtonThread(ControllerManager controllers)
	{
		Runnable r = new Runnable()
		{
			@Override
			public void run() 
			{
				while(true)
				{
					if(!hault)
					{
						controllers.update();
						ControllerIndex currController = controllers.getControllerIndex(0);
						
						for(int i = 0; i < triggerAxis.length; i++)
						{
							try {
								triggerAxis[i].val = currController.getAxisState(triggerAxis[i].getControllerAxis());
							} catch (ControllerUnpluggedException e) {
								e.printStackTrace();
							}
							
							if(checkAboveThresholdLow(triggerAxis[i].val) && triggerAxis[i] == TOGGLE_MOUSE_SIM)
							{
								mouseMove = !mouseMove;
								js.setText("Mouse Move: " + mouseMove);
								try {
									Thread.sleep(MOUSE_SIM_TOGGLE_WAIT);
								} catch (InterruptedException e) {
									e.printStackTrace();
								}
							}
						}
						
						boolean triggerSetting = checkAboveThresholdLow(TOGGLE_MOUSE_SPEED.val);
						
						for(int i = 0; i < thumbAxis.length; i++)
						{
							try {
								thumbAxis[i].val = currController.getAxisState(thumbAxis[i].getControllerAxis());
							} catch (ControllerUnpluggedException e) {
								e.printStackTrace();
							}
						}
						simulateAxis(thumbAxis, triggerSetting);
					}
					
					try {
						Thread.sleep(SLEEP_INTERVAL);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			}
		};
		Thread t = new Thread(r);
		t.start();
	}
	
	public void sendJoyPress(String axis)
	{
		js.addOutput(axis);
		String resp = HttpRequestJoy.executePutRequest(
				JoystickDriver.ENDPOINT,
				JoystickDriver.PORT_NUMBER,
				axis,
				JoystickDriver.REQUEST_TYPE_HEADER_KEY,
				JoystickDriver.REQUEST_FUNCTION
		);
		js.addOutput(resp);
	}
	
	public void sendButtonPress(String btn)
	{
		js.addOutput(btn);
		String resp = HttpRequestJoy.executePutRequest(
				JoystickDriver.ENDPOINT,
				JoystickDriver.PORT_NUMBER,
				btn,
				JoystickDriver.REQUEST_TYPE_HEADER_KEY,
				JoystickDriver.REQUEST_FUNCTION
		);
		js.addOutput(resp);
	}
}
