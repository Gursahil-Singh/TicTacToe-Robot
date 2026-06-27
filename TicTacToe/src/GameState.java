
public class GameState {

	private static boolean drawGrid = true;
	private static boolean drawCircle = false;
	private static boolean waitForTouch = false;
	private static boolean scanInput = false;
	private static boolean stopGame = true;
	
	public boolean getDrawGrid() {
		return GameState.drawGrid;
	}
	public boolean getDrawCircle() {
		return GameState.drawCircle;
	}
	public boolean getWaitForTouch() {
		return GameState.waitForTouch;
	}
	public boolean getScanInput() {
		return GameState.scanInput;
	}
	public boolean getStopGame() {
		return GameState.stopGame;
	}
	public void switchDrawGrid() {
		GameState.drawGrid = !drawGrid;
	}
	public void switchDrawCircle() {
		GameState.drawCircle = !drawCircle;
	}
	
	public void switchWaitForTouch() {
		GameState.waitForTouch = !waitForTouch;
	}
	public void switchScanInput() {
		GameState.scanInput = !scanInput;
	}
	public void stopGame() {
		if(drawGrid){
			drawGrid = !drawGrid ;
		}
		if(drawCircle){
			drawCircle = !drawCircle ;
		}
		if(waitForTouch){
			waitForTouch = !waitForTouch;
		}
		if(scanInput){
			scanInput = !scanInput;
		}
		if(stopGame){
			stopGame = !stopGame;
		}
	}
}
