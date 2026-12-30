package org.firstinspires.ftc.teamcode.I_Robot.subsystems.turret;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

public class TurretMotor {

    private DcMotorEx turret;

    private double kp = 0.0001;
    private double kd = 0.0;
    private double goalX = 0.0;
    private double lastError = 0;
    private double angleTolerance = 0.2;
    private final double MAX_POWER = 1.0;
    private double power = 0;

    private int MAX_ENCODER_TICKS_LEFT = Integer.MIN_VALUE;
    private int MAX_ENCODER_TICKS_RIGHT = Integer.MAX_VALUE;

    private final ElapsedTime timer = new ElapsedTime();

    public void init(HardwareMap hwMp){
        turret = hwMp.get(DcMotorEx.class, "turretMotor");
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }
    public void init(HardwareMap hwMp, String name){
        turret = hwMp.get(DcMotorEx.class, name);
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    // calibration functions to be called during init in OpMode

    // set/get kp
    public void setKp(double newKp){
        kp = newKp;
    }
    public double getKp(){
        return kp;
    }

    // set/get kd
    public void setKd(double newKd){
        kd = newKd;
    }
    public double getKd(){
        return kd;
    }

    // set/get angleTolerance
    public void setAngleTolerance(double angleTolerance){
        this.angleTolerance = angleTolerance;
    }
    public double getAngleTolerance() {
        return angleTolerance;
    }

    // set/get MAX_ENCODER_TICKS_LEFT
    public void setMAX_ENCODER_TICKS_LEFT(int max_encoder_ticks_left){
        this.MAX_ENCODER_TICKS_LEFT = max_encoder_ticks_left;
    }
    public double getMAX_ENCODER_TICKS_LEFT() {
        return MAX_ENCODER_TICKS_LEFT;
    }

    // set/get MAX_ENCODER_TICKS_RIGHT
    public void setMAX_ENCODER_TICKS_RIGHT(int max_encoder_ticks_right){
        this.MAX_ENCODER_TICKS_RIGHT = max_encoder_ticks_right;
    }
    public double getMAX_ENCODER_TICKS_RIGHT() {
        return MAX_ENCODER_TICKS_RIGHT;
    }

    // sets the power manually
    public void setPower(double power){
        power = Range.clip(power, -MAX_POWER, MAX_POWER);
        // if(MAX_ENCODER_TICKS_LEFT < turret.getCurrentPosition() || turret.getCurrentPosition() > MAX_ENCODER_TICKS_RIGHT) power = 0;
        turret.setPower(power);
    }

    public void resetTimer(){
        timer.reset();
    }

    public void update(AprilTagDetection detection){
        double deltaTime = timer.seconds();
        timer.reset();

        if(detection==null){
            turret.setPower(0);
            lastError = 0;
            return;
        }

        // start pd controller
        double error = goalX - detection.ftcPose.bearing;
        double pTerm = error * kp;

        double dTerm = 0;
        if(deltaTime > 0){
            dTerm = (error - lastError) / deltaTime * kd;
        }
        if(Math.abs(error) < angleTolerance) power = 0;
        else power = Range.clip(pTerm+dTerm, -MAX_POWER, MAX_POWER);

        if(MAX_ENCODER_TICKS_LEFT < turret.getCurrentPosition() || turret.getCurrentPosition() > MAX_ENCODER_TICKS_RIGHT) power = 0;

        turret.setPower(power);
        lastError = error;
    }
}
