import lejos.hardware.sensor.EV3GyroSensor;
import lejos.robotics.SampleProvider;
import lejos.robotics.chassis.Chassis;
import lejos.robotics.chassis.Wheel;
import lejos.robotics.chassis.WheeledChassis;
import lejos.robotics.navigation.MovePilot;
import lejos.robotics.subsumption.Behavior;
import lejos.hardware.lcd.LCD;
import lejos.hardware.motor.BaseRegulatedMotor;


public class drawGrid extends Thread implements Behavior{
	private Pen pen;
	final static float WHEEL_DIAMETER = 56;
	final static float AXLE_LENGTH = 170;
	final static int RIGHT = -88;
	final static int LEFT = 88;
	final static int LINE = 420;
	final static int CELL_LENGTH = 140;
	final static int PEN_OFFSET = 60;
	
	private EV3GyroSensor gyroScope;
	private BaseRegulatedMotor mLeft;
	private BaseRegulatedMotor mRight;
	private MovePilot pilot;
	
	GameState gameState = new GameState();
	
	drawGrid(Pen pen, EV3GyroSensor gyroScope, BaseRegulatedMotor mLeft, BaseRegulatedMotor mRight) {
		this.pen = pen;
		this.gyroScope = gyroScope;
		this.mLeft = mLeft;
		this.mRight = mRight;
	}
	
	public boolean takeControl() {
		 return gameState.getDrawGrid();
	}
	
	public void action() {
		
		Chassis chassis = buildChassis(mLeft,mRight);
		pilot = new MovePilot(chassis);
		pilot.setLinearSpeed(90);
		mLeft.setSpeed(180);
		mRight.setSpeed(180);
			
		LCD.drawString("Drawing Grid", 2, 2);
			
		//go to the start of the first horizontal line
		pilot.travel(CELL_LENGTH - PEN_OFFSET);
		rotate(RIGHT);
			
		//Draw first horizontal line
		drawLine(pilot);
			
		//go to start of second horizontal line
		rotate(LEFT);
		pilot.travel(CELL_LENGTH - (2 * PEN_OFFSET));
		rotate(LEFT);
			
		//Draw second horizontal line
		drawLine(pilot);
			
		//go to start of first vertical line
		rotate(RIGHT);
		pilot.travel(CELL_LENGTH - PEN_OFFSET);
		rotate(RIGHT);
		pilot.travel(CELL_LENGTH - PEN_OFFSET);
		rotate(RIGHT);
			
		//Draw first horizontal line
		drawLine(pilot);
			
		//go to start of second vertical line
		rotate(LEFT);
		pilot.travel(CELL_LENGTH - (2 * PEN_OFFSET));
		rotate(LEFT);
			
		//Draw second horizontal line
		drawLine(pilot);
			
		//Reset back to starting point
		rotate(RIGHT);
		pilot.travel(CELL_LENGTH - (2 * PEN_OFFSET));
		rotate(RIGHT);
		pilot.travel(LINE);
		rotate(RIGHT);
		pilot.travel(LINE - PEN_OFFSET);
		rotate(RIGHT);
			
		LCD.clear();
		//Sets this boolean to false so that this behavior doesn't run again.
		gameState.switchDrawGrid();	
	}	
	
	
	public void suppress() {
		LCD.clear();
		pilot.stop();
	}
	
	private void drawLine(MovePilot pilot){
		pen.Down();
		pilot.travel(LINE); 
		pen.Up();
	}
	
	public void rotate(float deg) {	
		//reset any previous measurement
		gyroScope.reset();
		
		//check angle of rotation
		SampleProvider sp = gyroScope.getAngleMode();
		float angle[] = new float[1];
		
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
	// Build a Chassis...
	public static Chassis buildChassis(BaseRegulatedMotor mL,BaseRegulatedMotor mR) {
		Wheel wLeft = WheeledChassis.modelWheel(mL, WHEEL_DIAMETER).offset(-AXLE_LENGTH / 2);
		Wheel wRight = WheeledChassis.modelWheel(mR, WHEEL_DIAMETER).offset(AXLE_LENGTH / 2);
		Chassis chassis = new WheeledChassis((new Wheel[] { wRight, wLeft }), WheeledChassis.TYPE_DIFFERENTIAL);
		return chassis;
	}
}
