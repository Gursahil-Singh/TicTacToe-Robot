import lejos.hardware.lcd.LCD;
import lejos.hardware.motor.BaseRegulatedMotor;
import lejos.hardware.sensor.EV3GyroSensor;
import lejos.robotics.SampleProvider;
import lejos.robotics.chassis.Chassis;
import lejos.robotics.chassis.Wheel;
import lejos.robotics.chassis.WheeledChassis;
import lejos.robotics.navigation.MovePilot;
import lejos.robotics.subsumption.Behavior;

public class Drawing extends Thread implements Behavior {
	private MovePilot pilot;
	private BestMove move;
	private int x, y;
	private Pen pen;
	private EV3GyroSensor gyroScope;
	private BaseRegulatedMotor mLeft;
	private BaseRegulatedMotor mRight;
	final static float WHEEL_DIAMETER = 56;
	final static float AXLE_LENGTH = 170;
	final static int CELL_LENGTH = 140;
	final static int PEN_OFFSET = 60;
	final static int RIGHT = -88;
	final static int LEFT = 88;
	Voice voice;
	GameState gameState = new GameState();
	
	public Drawing(Pen pen, BestMove move, EV3GyroSensor gyroScope, BaseRegulatedMotor mLeft, BaseRegulatedMotor mRight, Voice voice) {
		this.pen = pen; 
		this.move = move;
		this.gyroScope = gyroScope;
		this.mLeft = mLeft;
		this.mRight = mRight;
		this.voice = voice;
	}
	
	public boolean takeControl() { 
		return gameState.getDrawCircle();
	}
	 
	public void action() {
			LCD.drawString("Drawing Circle at ", 2, 2);
			Chassis chassis = buildChassis(mLeft,mRight);
			pilot = new MovePilot(chassis);
			pilot.setLinearSpeed(90);
			mLeft.setSpeed(180);
			mRight.setSpeed(180);
			
			int[] box = move.findBestMove();
			move.updateWinStatus();
			
			voice.setFirstAudioPlayed();
			voice.playSound(voice.decideSound(move, box));
			
			x = box[0];
			y = box[1];
			
			
			LCD.drawString("X: " + x, 2, 3);
			LCD.drawString("Y: " + y, 2, 4);
			
			// go to box
			
			//goes to middle of cells x axis
			int xDistance = CELL_LENGTH/2 + (CELL_LENGTH*(-(x - 2))); //reverses multiplying by 0,1,2
			pilot.travel(xDistance);
			
			//turn right to go along y axis
			rotate(RIGHT);
			
			//go to middle of cell
			int yDistance = CELL_LENGTH/2 + (CELL_LENGTH * y);
			pilot.travel(yDistance);
			
			//draw a circle
			pen.Down();
			rotate(RIGHT * 4);
			pen.Up(); 
			
			//go back to starting position
			rotate(RIGHT * 2);
			pilot.travel(yDistance);
			rotate(RIGHT);
			rotate(LEFT*2);
			pilot.travel(xDistance);
			rotate(LEFT*2);
			
			gameState.switchDrawCircle();
			gameState.switchWaitForTouch();
			
			LCD.clear();
		}
	
	public void suppress() {
		LCD.clear();
		pilot.stop();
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
	
	public static Chassis buildChassis(BaseRegulatedMotor mL,BaseRegulatedMotor mR) {
		Wheel wLeft = WheeledChassis.modelWheel(mL, WHEEL_DIAMETER).offset(-AXLE_LENGTH / 2);
		Wheel wRight = WheeledChassis.modelWheel(mR, WHEEL_DIAMETER).offset(AXLE_LENGTH / 2);
		Chassis chassis = new WheeledChassis((new Wheel[] { wRight, wLeft }), WheeledChassis.TYPE_DIFFERENTIAL);
		return chassis;
	}
}
