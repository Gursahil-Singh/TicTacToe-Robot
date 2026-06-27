import lejos.hardware.Button;
import lejos.robotics.subsumption.Behavior;

public class EmergencyStop extends Thread implements Behavior{
	public boolean stop = false;
	GameState gameState = new GameState();
	
	public boolean takeControl(){
		if(Button.ESCAPE.isDown()){
			return gameState.getStopGame();
		}else return false;
	}
	
	public void action() {
		if(!stop) {
			gameState.stopGame();
		}
	}
	
	public void suppress(){
		stop = true;
	}
}
