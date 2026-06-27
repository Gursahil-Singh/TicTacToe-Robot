import lejos.hardware.Battery;
import lejos.hardware.Button;
import lejos.hardware.Sound;
import lejos.hardware.lcd.LCD;
import lejos.robotics.subsumption.Behavior;
import lejos.utility.Delay;

public class BatteryLevel extends Thread implements Behavior{
	private boolean lowLevel = true;
	private float batLevel = 6.8f;// Lowest value it shows is 6.5
	GameState gameState = new GameState();
	
	public boolean takeControl(){
		if((Battery.getVoltage()<=batLevel)) {
			return gameState.getStopGame();
		}return false;
	}
	
	public void action() {
		if(lowLevel) {
			Button.LEDPattern(4);
			Sound.beepSequenceUp();
			LCD.drawString("Help I'm Dying!!!", 1, 2);
			Delay.msDelay(3000);
			LCD.clear();
			gameState.stopGame();
		}
	}
	
	public void suppress(){
		lowLevel = false;
	}
}
	
	

