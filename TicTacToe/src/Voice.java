import lejos.hardware.Sound;
import java.util.Random;
import java.io.File;

public class Voice {
	private boolean firstAudioPlayed = false;
	
	private String[] player_goes_first = {"player_goes_first_1.wav", "player_goes_first_2.wav"};
	private String[] robot_goes_first = {"robot_goes_first_1.wav", "robot_goes_first_2.wav"};
	private String[] intercept = {"intercept_1.wav"};
	private String[] trash_talk = {"generic_trash_talk_1.wav"};
	private String[] generic_trash_talk = {"generic_trash_talk_2.wav", "generic_trash_talk_3.wav"};
	
	public int pickRandom(String[] arr) {
		Random rand = new Random();
		return rand.nextInt(arr.length);
	}
	
	public void setFirstAudioPlayed() {
		this.firstAudioPlayed = true;
	}
	
	public File decideSound(BestMove move, int[] nextMove) {
		if (!firstAudioPlayed) {	
			if (move.isPlayerFirst()) {
				return(new File(player_goes_first[pickRandom(player_goes_first)]));
			} else {
				return(new File(robot_goes_first[pickRandom(robot_goes_first)]));
			}
		}
		
		//Duplicating the existing board onto a temporary board, then testing to see if the robot's next move will result in it winning
		BestMove temp_move = move;
		String[][] temp_board = temp_move.getBoard();
		temp_board[nextMove[0]][nextMove[1]] = temp_move.getSymbol("opponent");
		temp_move.setBoard(temp_board);
		
		if (temp_move.checkForWin(temp_board) == 10) {
			//If 10 is returned, the robot intercepts the player's attempt to win
			return(new File(intercept[pickRandom(intercept)]));
		}
		
		if (move.checkProgress(move.getBoard(), move.getSymbol("opponent"))) {
			return(new File(trash_talk[pickRandom(trash_talk)]));
		}
		
		return(new File(generic_trash_talk[pickRandom(generic_trash_talk)]));
	}
	
	public int playSound(File file) {
		return Sound.playSample(file);
	}

}
