package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp
public class TurretTest extends OpMode {

    public DcMotorEx flywheel;
    public String flywheelMode;
    public String flywheelStatus;
    public double flywheelVelocity;
    public double flywheelPollenVelocity = 1100;
    public double flywheelNectarVelocity = 1200;

    public Servo leftShooterServo;
    public Servo rightShooterServo;

    private double rightShooterServoPollenPosition = 0.5;
    private double rightShooterServoNectarPosition = 0.3;
    private double leftShooterServoPollenPosition = 1 - rightShooterServoPollenPosition;
    private double leftShooterServoNectarPosition = 1 - rightShooterServoNectarPosition;

    @Override
    public void init(){
        // initialize flywheel
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // initialize left and right servo shooters
        leftShooterServo = hardwareMap.get(Servo.class, "leftShooterServo");
        rightShooterServo = hardwareMap.get(Servo.class, "rightShooterServo");

        // initialize shooter to pollen mode
        flywheelMode = "pollen";
        flywheelStatus = "off";
        leftShooterServo.setPosition(leftShooterServoPollenPosition);
        rightShooterServo.setPosition(rightShooterServoPollenPosition);
        flywheelVelocity = flywheelPollenVelocity;
    }
    @Override
    public void loop(){
        if(gamepad2.dpadUpWasPressed()){
            // go to pollen position
            leftShooterServo.setPosition(leftShooterServoPollenPosition);
            rightShooterServo.setPosition(rightShooterServoPollenPosition);
            flywheelVelocity = flywheelPollenVelocity;
        }else if(gamepad2.dpadDownWasPressed()){
            // go to nectar position
            leftShooterServo.setPosition(leftShooterServoNectarPosition);
            rightShooterServo.setPosition(rightShooterServoNectarPosition);
            flywheelVelocity = flywheelNectarVelocity;
        }
        if(gamepad2.aWasPressed()){
            if(flywheelMode.equals("off")){
                flywheelMode = "on";
                flywheel.setVelocity(flywheelVelocity);
            }else{
                flywheelMode = "off";
                flywheel.setVelocity(0.0);
            }
        }

        // adjust shooter positioning (gamepad2)
        if(gamepad2.psWasPressed()){ // toggle between pollen and nectar modes
            if(flywheelMode.equals("pollen")){ // toggle to nectar
                telemetry.speak("Activating Nectar Mode");
                flywheelMode = "nectar";
                leftShooterServo.setPosition(leftShooterServoNectarPosition);
                rightShooterServo.setPosition(rightShooterServoNectarPosition);
                flywheelVelocity = flywheelNectarVelocity;
            }else{ // toggle to pollen
                telemetry.speak("Activating Pollen Mode");
                flywheelMode = "pollen";
                leftShooterServo.setPosition(leftShooterServoPollenPosition);
                rightShooterServo.setPosition(rightShooterServoPollenPosition);
                flywheelVelocity = flywheelPollenVelocity;
            }
        }

        // adjust flywheel velocity (gamepad2)
        if(gamepad2.dpadUpWasPressed()) {
            flywheelVelocity += 100;
            if(flywheelStatus.equals("on")) flywheel.setVelocity(flywheelVelocity);
        }
        else if(gamepad2.dpadDownWasPressed() && flywheelVelocity >= 100) {
            flywheelVelocity -= 100;
            if(flywheelStatus.equals("on")) flywheel.setVelocity(flywheelVelocity);
        }
        else if(gamepad2.dpadRightWasPressed()) {
            flywheelVelocity += 10;
            if(flywheelStatus.equals("on")) flywheel.setVelocity(flywheelVelocity);
        }
        else if(gamepad2.dpadLeftWasPressed() && flywheelVelocity >= 10) {
            flywheelVelocity -= 10;
            if(flywheelStatus.equals("on")) flywheel.setVelocity(flywheelVelocity);
        };

        // flywheel controls (gamepad2)
        if(gamepad2.rightBumperWasPressed()){
            if(flywheelStatus.equals("on")){
                telemetry.speak("Deactivating Flywheel");
                flywheelStatus="off";
                flywheel.setVelocity(0.0);
            }else{
                telemetry.speak("Activating Flywheel");
                flywheelStatus="on";
                flywheel.setVelocity(flywheelVelocity);
            }
        }else if(gamepad2.leftBumperWasPressed()){
            if(flywheelStatus.equals("on")){
                telemetry.speak("Deactivating Flywheel");
                flywheelStatus="off";
                flywheel.setVelocity(0.0);
            }else{
                telemetry.speak("Activating Flywheel");
                flywheelStatus="on";
                flywheel.setVelocity(-flywheelVelocity);
            }
        }

        /*
        if(gamepad2.right_bumper) flywheel.setVelocity(flywheelVelocity); // if gamepad2's left bumper is pressed, set the flywheel's velocity in ticks per second
        else if(gamepad2.left_bumper) flywheel.setVelocity(-flywheelVelocity);
        else flywheel.setVelocity(0.0); // otherwise, stop the flywheel
        */

        // telemetry
        telemetry.addLine("TurretTest Data");
        telemetry.addData("Flywheel Mode", flywheelMode);
        telemetry.addData("FlyV Target", flywheelVelocity + " tps");
        telemetry.addData("FlyV Real", flywheel.getVelocity() + " tps");
        // telemetry.addLine("Odometry Pods");
        // telemetry.addData("Left", leftPod.getCurrentPosition());
        // telemetry.addData("Right", rightPod.getCurrentPosition());
        // telemetry.addData("Strafe", strafePod.getCurrentPosition());
        telemetry.update();
    }
}
