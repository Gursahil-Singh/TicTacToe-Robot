import java.io.File;

import lejos.hardware.lcd.LCD;
import lejos.robotics.subsumption.Behavior;
import lejos.utility.Delay;

public class Result extends Thread implements Behavior{

	private BestMove move;
	private boolean flag = true;
	GameState gameState = new GameState();
	public Result(BestMove move){
		this.move = move;
	}
	public boolean takeControl() {
		String[][] board = move.getBoard();
		if((move.isGameOver()) || (move.isGameOver(board))){
			return gameState.getStopGame();
		}else return false;
	}
	
	public void action() {
		if(flag) {
			String result;
			if(move.isGameOver()) {
				result = move.getWinner();
			}else {
				move.updateWinStatus();
				result = move.getWinner();
			}
			Voice voice = new Voice();
			voice.playSound(new File("game_over.wav"));
			if(result.equals("draw")){
				LCD.drawString("It's a Draw!!!", 0, 2);
				Delay.msDelay(10000);
				LCD.clear();
			}else if(result.equals("o")){
				LCD.drawString("HAHA I WON!", 0, 2);
				Delay.msDelay(10000);
				LCD.clear();
			}else {
				LCD.drawString("You WON!", 0, 2);
				LCD.drawString(result, 0, 3);
				Delay.msDelay(10000);
				LCD.clear();
			}
		}
		gameState.stopGame();
	}
	
	public void suppress(){
		this.flag = false;
		LCD.clear();
	}
}
