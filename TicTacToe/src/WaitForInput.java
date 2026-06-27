import lejos.hardware.lcd.LCD;
import lejos.hardware.sensor.EV3TouchSensor;
import lejos.robotics.SampleProvider;
import lejos.robotics.subsumption.Behavior;

public class WaitForInput extends Thread implements Behavior{
	private EV3TouchSensor touchSensor;
	private boolean flag = true;
	GameState gameState = new GameState();
	
	WaitForInput(EV3TouchSensor touch){
		this.touchSensor = touch;
	}
	
	public boolean takeControl() {
		return gameState.getWaitForTouch();
	}
	public void action() {
		LCD.drawString("Waiting fot touch sensor", 2, 2);
		
		while(flag){
			SampleProvider sp = touchSensor.getTouchMode(); 
			int touchValue = 0; 
			float pressed[] = new float[1]; 
			sp.fetchSample(pressed, 0); 
			touchValue =(int)pressed[0]; 
			if(touchValue == 1) { 
				gameState.switchWaitForTouch();
				if(!gameState.getScanInput())gameState.switchScanInput();
				break;
			}
		}
		LCD.clear();
	}
	public void suppress() {
		LCD.clear();
		flag = false;
	}
}
