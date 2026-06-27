import lejos.hardware.motor.BaseRegulatedMotor;
import lejos.robotics.subsumption.Arbitrator;
import lejos.robotics.subsumption.Behavior;
import lejos.hardware.motor.EV3LargeRegulatedMotor;
import lejos.hardware.motor.EV3MediumRegulatedMotor;
import lejos.hardware.port.MotorPort;
import lejos.hardware.port.SensorPort;
import lejos.hardware.sensor.EV3ColorSensor;
import lejos.hardware.sensor.EV3GyroSensor;
import lejos.hardware.sensor.EV3TouchSensor;

public class Main {
	public static void main(String[] args) {
		// Initializing stuff...
		BaseRegulatedMotor mLeft = new EV3LargeRegulatedMotor(MotorPort.A);
		BaseRegulatedMotor mRight = new EV3LargeRegulatedMotor(MotorPort.B);
		BaseRegulatedMotor mPen = new EV3MediumRegulatedMotor(MotorPort.C);
		
		EV3GyroSensor gyroScope = new EV3GyroSensor(SensorPort.S2);
		EV3ColorSensor colorSensor = new EV3ColorSensor(SensorPort.S1);
		EV3TouchSensor touchSensor = new EV3TouchSensor(SensorPort.S3);
		
		Pen pen = new Pen(mPen);
		
		startScreen screen = new startScreen();
		//Print the starting screen
		screen.printScreen();
		
		GameState gameState =new GameState();
		
		//creating board..
		String[][] board = {{"","",""},{"","",""},{"","",""}};
		BestMove move = new BestMove(board,"x",gameState.getWaitForTouch());
		
		Voice voice = new Voice();
		voice.playSound(voice.decideSound(move, null));
		
		//Initializing behaviors
		Behavior drawGrid = new drawGrid(pen, gyroScope , mLeft, mRight);
		Behavior scanInput = new ScanInput(colorSensor, move, gyroScope ,mLeft,mRight);
		Behavior drawMove = new Drawing(pen, move, gyroScope, mLeft, mRight , voice);
		Behavior touch = new WaitForInput(touchSensor);
		Behavior eStop = new EmergencyStop();
		Behavior lowBattery = new BatteryLevel();
		Behavior result = new Result(move);
		
		//Creating arbitrator with behaviors
		Behavior[] behaviors = {scanInput, touch, result, drawMove, drawGrid, eStop, lowBattery};
		Arbitrator arbitrator = new Arbitrator(behaviors);
			
		// Start the arbitrator
        arbitrator.go();
        

	}
	
	
}
