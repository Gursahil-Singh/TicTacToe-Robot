import java.util.ArrayList;
import lejos.hardware.lcd.LCD;
import lejos.hardware.motor.BaseRegulatedMotor;
import lejos.hardware.sensor.EV3ColorSensor;
import lejos.hardware.sensor.EV3GyroSensor;
import lejos.hardware.sensor.SensorMode;
import lejos.robotics.SampleProvider;
import lejos.robotics.chassis.Chassis;
import lejos.robotics.chassis.Wheel;
import lejos.robotics.chassis.WheeledChassis;
import lejos.robotics.navigation.MovePilot;
import lejos.robotics.subsumption.Behavior;
import lejos.utility.Delay;

public class ScanInput extends Thread implements Behavior{
	private EV3GyroSensor gyroScope;
	private EV3ColorSensor colorSensor;
	private BestMove move;
	private BaseRegulatedMotor mLeft;
	private BaseRegulatedMotor mRight;
	private String[][] board;
	
	private MovePilot pilot;
	private ArrayList<Integer> unmarkedBoxes = new ArrayList<>();
	private boolean inputFound = false;
	private int input = 0;
	
	final static float WHEEL_DIAMETER = 56;
	final static float AXLE_LENGTH = 170;
	final static int RIGHT = -88;
	final static int LEFT = 88;
	final static int LINE = 420;
	final static int CELL_LENGTH = 140;
	final static int PEN_OFFSET = 60;
	final static int SCANNER_OFFSET = 50;
	final static float COLOR_LEVEL = 0.22f;
	
	GameState gameState = new GameState();
	
	ScanInput(EV3ColorSensor colorSensor, BestMove move, EV3GyroSensor gyroScope,BaseRegulatedMotor mLeft,BaseRegulatedMotor mRight){
		this.colorSensor = colorSensor;
		this.move = move;
		this.gyroScope = gyroScope;
		this.mLeft = mLeft;
		this.mRight = mRight;
	}
	
	public boolean takeControl() {
		return gameState.getScanInput();
	}
	
	public void action() {
	
			Chassis chassis = buildChassis(mLeft,mRight);
			pilot = new MovePilot(chassis);
			pilot.setLinearSpeed(90);
			mLeft.setSpeed(180);
			mRight.setSpeed(180);
			
			LCD.drawString("Going to Scan Input", 2, 2);
			
			//Sets the board to latest one
			board = move.getBoard();
			
			//Clears the array for when the code is run again
			unmarkedBoxes.clear();
			
			//find unmarked boxes and labels them from 1 to 9
			for(int i = 0; i < 3; i++){
				for(int j = 0; j < 3; j++) {
					int row;
					if(i == 0){
						row = 1;
					}else if(i == 1){
						row = 4;
					}else {
						row = 7;
					}
					
					if (board[i][j].equals("")) {
						int box = row + j;
						unmarkedBoxes.add(box);
					}
				}
			}
			
			//Scan the board for an input
			scanBoard();
			
			//Sets the board to latest one
			move.setBoard(board);
			
			LCD.drawInt(input, 2, 3);
			Delay.msDelay(3000);
				//checks if the robot was able to read the input
			if(inputFound) {
				if(!gameState.getDrawCircle())gameState.switchDrawCircle();
				inputFound = false;
				input = 0;
			}
			else {
				//reset and call touch behavior again if no input was scanned
				rotate(RIGHT * 2);
				pilot.travel((CELL_LENGTH *5/2) - PEN_OFFSET);
				rotate(RIGHT * 2);
				gameState.switchWaitForTouch();
			}
			
			LCD.clear();
			gameState.switchScanInput();
			
			
			
		}	
	
	
	public void suppress() {
		pilot.stop();
		LCD.clear();
	}
	
	private void scanBoard() {//Scans the grid from bottom to top
		int i = 0;
		int j = 0;
		while(true) {
			scanThirdRow();
			if(inputFound){
				//updates the board
				i = 2;
				j = input - 7;
				board[i][j] = "x";
				
				//reset position
				rotate(RIGHT * 2);
				pilot.travel((CELL_LENGTH/2) - PEN_OFFSET);
				rotate(RIGHT * 2);
				break;
			}
			scanSecondRow();
			if(inputFound){
				//updates the board
				i = 1;
				j = input - 4;
				board[i][j] = "x";
				
				//reset position
				rotate(RIGHT * 2);
				pilot.travel((CELL_LENGTH *3/2) - PEN_OFFSET);
				rotate(RIGHT * 2);
				break;
			}
			scanFirstRow();
			if(inputFound){
				//updates the board
				j = input - 1;
				board[i][j] = "x";
				
				//reset position
				rotate(RIGHT * 2);
				pilot.travel((CELL_LENGTH *5/2) - PEN_OFFSET);
				rotate(RIGHT * 2);
				break;
			}
			break;
		}
		if(input == 0) {
			LCD.clear();
			LCD.drawString("Make input more", 2, 2);
			LCD.drawString("clear!", 2, 3);
			Delay.msDelay(5000);
		}
	}
	
	private void startScanning(int i) {	
		SensorMode light = colorSensor.getRedMode();
		float colorLevel[] = new float[1];
		
		pilot.travel((CELL_LENGTH - SCANNER_OFFSET - 10), true);//"true" allows to run next lines of code
		
		while(pilot.isMoving()) {
			LCD.drawString(Float.toString(colorLevel[0]), 0, 4);
			light.fetchSample(colorLevel, 0);
			if(colorLevel[0] <= COLOR_LEVEL) {
				inputFound = true;
				if(input==0)input = i;
			}	
		}
	}
	
	private void scanFirstRow(){
		pilot.travel(CELL_LENGTH);
		
		if(firstRowContains(unmarkedBoxes)) {
			rotate(RIGHT);
			for(int i = 1; i<4 ; i++) {
				if(unmarkedBoxes.contains(i)) {
					//turn on scanning
					startScanning(i);
				}
				else {
					pilot.travel((CELL_LENGTH - SCANNER_OFFSET - 10));
				}
				
				pilot.travel(SCANNER_OFFSET + 10);
			}
			rotate(RIGHT * 2);
			pilot.travel(LINE);
			rotate(RIGHT);
			
		}
	}
	private void scanSecondRow(){
		pilot.travel(CELL_LENGTH);
		
		if(secondRowContains(unmarkedBoxes)) {
			rotate(RIGHT);
			for(int i = 4; i<7 ; i++) {
				if(unmarkedBoxes.contains(i)) {
					//turn on scanning
					startScanning(i);
				}
				else {
					pilot.travel((CELL_LENGTH - SCANNER_OFFSET - 10));
				}
				
				pilot.travel(SCANNER_OFFSET + 10);
			}
			rotate(RIGHT * 2);
			pilot.travel(LINE);
			rotate(RIGHT);
		}
	}
	private void scanThirdRow(){
		pilot.travel((CELL_LENGTH/2) - PEN_OFFSET); 
		
		if(thirdRowContains(unmarkedBoxes)) {
			rotate(RIGHT);
			for(int i = 7; i<10 ; i++) {
				if(unmarkedBoxes.contains(i)) {
					//turn on scanning
					startScanning(i);
				}
				else {
					pilot.travel((CELL_LENGTH - SCANNER_OFFSET - 10));
				}
				
				pilot.travel(SCANNER_OFFSET + 10);
			}
			rotate(RIGHT * 2);
			pilot.travel(LINE);
			rotate(RIGHT);
		}
	}
	
	private boolean firstRowContains(ArrayList<Integer> array){
		return(array.contains(1) || array.contains(2) || array.contains(3));
	}
	private boolean secondRowContains(ArrayList<Integer> array){
		return(array.contains(4) || array.contains(5) || array.contains(6));
	}
	private boolean thirdRowContains(ArrayList<Integer> array){
		return(array.contains(7) || array.contains(8) || array.contains(9));
	}
	public void rotate(float deg) {	
		
		//reset any previous measurement
		gyroScope.reset();
		
		//check angle of rotation
		SampleProvider sp = gyroScope.getAngleMode();
		float angle[] = new float[1];
		//sp.fetchSample(angle, 0);
		
		//keep turning
		if(deg < 0.0f){
			while(true) {
				sp.fetchSample(angle, 0);
				if(angle[0] <= deg) {
					break; 
				}	
				mRight.forward();
			}
			mRight.stop();
		}
		else {	
			while(true) {
				sp.fetchSample(angle, 0); 
				if(angle[0] >= deg) {
					break;
				}
				mLeft.forward();
			}
			mLeft.stop();
		}
		
	}
	public static Chassis buildChassis(BaseRegulatedMotor mL,BaseRegulatedMotor mR) {
		Wheel wLeft = WheeledChassis.modelWheel(mL, WHEEL_DIAMETER).offset(-AXLE_LENGTH / 2);
		Wheel wRight = WheeledChassis.modelWheel(mR, WHEEL_DIAMETER).offset(AXLE_LENGTH / 2);
		Chassis chassis = new WheeledChassis((new Wheel[] { wRight, wLeft }), WheeledChassis.TYPE_DIFFERENTIAL);
		return chassis;
	}
}
