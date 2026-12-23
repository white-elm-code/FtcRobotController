package org.firstinspires.ftc.teamcode.brogan;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

public class TurretMechanismTutorial {

    private DcMotorEx turret;

    private double kp = 0.0001;
    private double kd = 0.0;
    private double goalX = 0.0;
    private double lastError = 0;
    private double angleTolerance = 0.2;
    private final double MAX_POWER = 0.6;
    private double power = 0;
    private final ElapsedTime timer = new ElapsedTime();

    public void init(HardwareMap hwMp){
        turret = hwMp.get(DcMotorEx.class, "turret");
        turret.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void setKp(double newKp){
        kp = newKp;
    }
    public double getKp(){
        return kp;
    }
    public void setKd(double newKd){
        kd = newKd;
    }
    public double getKd(){
        return kd;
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

        // safety goes here

        turret.setPower(power);
        lastError = error;
    }
}
