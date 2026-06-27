import lejos.hardware.motor.BaseRegulatedMotor;

public class Pen {
	private BaseRegulatedMotor mPen;
	
	public Pen(BaseRegulatedMotor mPen){
		this.mPen = mPen;
	}
	
	public void Down(){
		mPen.rotate(50); 
		mPen.waitComplete();
	}
	
	public void Up(){
		mPen.rotate(-50);
		mPen.waitComplete();
	}
}
