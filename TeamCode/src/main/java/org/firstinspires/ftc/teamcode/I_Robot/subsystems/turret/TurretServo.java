package org.firstinspires.ftc.teamcode.I_Robot.subsystems.turret;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

public class TurretServo {

    // turret variables
    private String turretServoName;
    private Servo turretServo;

    // update variables
    public boolean hasLastError = false;
    public double kp = 0.001;
    public double kd = 0;
    public double targetPosition = 0.5;
    public double targetAlignment = 0;
    public double error = 0;
    public double lastError = 0;
    public double angleTolerance = 2.0;
    public double maxPositionChange = 0.2;
    private final ElapsedTime turretElapsedTimer = new ElapsedTime();

    // constructors
    public TurretServo(){ this.turretServoName = "turretServo"; }
    public TurretServo(String turretServoName){ this.turretServoName = turretServoName; }

    public void init(HardwareMap hwMp, Telemetry telemetry){
        this.turretServo = hwMp.get(Servo.class, this.turretServoName);
    }

    public void setPosition(double position){ turretServo.setPosition(position); }
    public void resetTimer(){ turretElapsedTimer.reset(); }

    public double getKp(){ return this.kp; }
    public void setKp(double kp){ this.kp = kp; }
    public void incKp(double inc){ this.kp += inc; }
    public double getKd(){ return this.kd; }
    public void setKd(double kd){ this.kd = kd; }
    public void incKd(double inc){ this.kd += inc; }
    public double getAngleTolerance(){ return this.angleTolerance; }
    public void setAngleTolerance(double angleTolerance){ this.angleTolerance = angleTolerance; }
    public void incAngleTolerance(double inc){ this.angleTolerance += inc; }

    public void update(AprilTagDetection detection){
        double deltaTime = turretElapsedTimer.seconds();
        turretElapsedTimer.reset();

        if(detection == null || detection.ftcPose == null){
            lastError = 0;
            hasLastError = false;
            return;
        }

        error = targetAlignment - detection.ftcPose.bearing;
        double pTerm = error * kp;

        double dTerm = 0;
        if(hasLastError && deltaTime>0){
            dTerm = (error - lastError) / deltaTime * kd;
        }
        if(!(Math.abs(error) < angleTolerance)){
            targetPosition += Range.clip(pTerm+dTerm, -maxPositionChange, maxPositionChange);
        }

        turretServo.setPosition(targetPosition = Range.clip(targetPosition, 0.0, 1.0));
        lastError = error;
        hasLastError = true;
    }

}
