import lejos.hardware.Button;
import lejos.hardware.lcd.LCD;
import lejos.utility.Delay;

public class startScreen {
	
public void printScreen(){
		LCD.drawString("WELCOME!", 2, 2);
		Delay.msDelay(2000);
		LCD.clear();
		LCD.drawString("Version 8", 2, 1);
		LCD.clear();
		Delay.msDelay(1000);
		LCD.drawString("Authors:",0,2);
		Delay.msDelay(1000);
		LCD.drawString("Diego Lopez",0,3);
		Delay.msDelay(1000);
		LCD.drawString("Gursahil Singh",0,4);
		Delay.msDelay(1000);
		LCD.drawString("Ayush Phembu",0,5);
		Delay.msDelay(1000);
		LCD.drawString("Isaac Anadi",0,6);
		Button.ENTER.waitForPressAndRelease();
		LCD.clear();
		GameState gameState = new GameState();
		LCD.drawString("Choose turn", 0, 2);
		LCD.drawString("First:  Up", 0, 3);
		LCD.drawString("Second: Down", 0, 4);
		while(true) {
			if(Button.UP.isDown()) {
				gameState.switchWaitForTouch();
				break;
			}else if(Button.DOWN.isDown()){
				gameState.switchDrawCircle();
				break;
			}
		}
		LCD.clear();
	}
}
