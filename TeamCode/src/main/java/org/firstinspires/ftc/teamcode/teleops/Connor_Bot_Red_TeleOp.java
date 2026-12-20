package org.firstinspires.ftc.teamcode.teleops;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.I_Robot.Robot;

@Disabled
@TeleOp
public class Connor_Bot_Red_TeleOp extends OpMode {

    // subsystem variables
    Robot robby;

    // intake variables
    private DcMotorEx intakeMotor1;
    private DcMotorEx intakeMotor2;
    private DcMotorEx intakeMotor3;

    // shooter variables
    private Servo leftShooterServo;
    private Servo rightShooterServo;
    // define the positions for the different ball sizes (works because the servos are roughly programmed on a 180 degree max rotation)
    private double rightShooterServoPollenPosition = 0.5; //0.15;
    private double rightShooterServoNectarPosition = 0.3; //0.39;
    private double leftShooterServoPollenPosition = 1.0 - rightShooterServoPollenPosition;
    private double leftShooterServoNectarPosition = 1.0 - rightShooterServoNectarPosition;

    // flower intake variables
    public Servo flowerIntake;
    String flowerMode;
    private double flowerIntakeUp = 0.5;
    private double flowerIntakeDown = 1.0;

    // flywheel variables
    private DcMotorEx flywheel;
    private String flywheelMode;
    private String flywheelStatus;
    private int flywheelVelocity;
    private int flywheelPollenVelocity = 1200;
    private int flywheelNectarVelocity = 1330;

    // alliance specific variables
    private String[] targetCellNames = {"RED AUDIENCE", "RED SCORING"};

    @Override
    public void init(){
        // create and initialize a new Robot class named Robby
        robby = new Robot("Robby", Robot.DrivetrainType.MECANUM, hardwareMap);
        robby.init();
        robby.config("FORWARD", "REVERSE", "FORWARD", "REVERSE"); // configure Robby's drivetrain
        robby.drivetrain.setMotorPower(1.0);

        // initialize the intake motors
        intakeMotor1 = hardwareMap.get(DcMotorEx.class, "intake_motor_1"); // powers the front intake
        intakeMotor2 = hardwareMap.get(DcMotorEx.class, "intake_motor_2"); // powers the inner flapper thingy
        intakeMotor3 = hardwareMap.get(DcMotorEx.class, "intake_motor_3"); // powers the vertical intake

        // initialize the servos for the mixable shooter
        leftShooterServo = hardwareMap.get(Servo.class, "left_shooter_servo"); // powers the left shooter positioning servo
        rightShooterServo = hardwareMap.get(Servo.class, "right_shooter_servo"); // powers the right shooter positioning servo
        // initialize the shooter to a default position
        flywheelMode = "pollen";
        leftShooterServo.setPosition(leftShooterServoPollenPosition);
        rightShooterServo.setPosition(rightShooterServoPollenPosition);
        flywheelVelocity = flywheelPollenVelocity;

        // initialize the flywheel motor
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        flywheelStatus = "off";

        // initialize the flower intake
        flowerMode = "up";
        flowerIntake = hardwareMap.get(Servo.class, "flower_power");
        flowerIntake.setPosition(flowerIntakeUp);

        // return ok
        telemetry.addLine("uciok");
        telemetry.addLine("readyok");
        telemetry.addLine("bestmove win");
        telemetry.speak("Go Iron! Eagles!");
        telemetry.update();
    }

    @Override
    public void loop(){

        // gamepad1 controls the driving (and sometimes the shooting)
        // gamepad2 controls the shooting and intake

        /*
         * ======================================================================
         * Gamepad 2 Controls
         * ======================================================================
         *
         * home/ps -- toggle shooter between pollen and nectar modes
         *
         * dpadUp -- increase flywheel velocity by 100tps
         * dpadDown -- decrease flywheel velocity by 100tps
         * dpadLeft -- increase flywheel velocity by 10tps
         * dpadRight -- decrease flywheel velocity by 10tps
         *
         * left_bumper -- toggle flywheel on/off between -flywheelVelocity/0
         * right_bumper -- toggle flywheel on/off between +flywheelVelocity/0
         *
         * left_trigger -- outake all
         * right_trigger -- intake all
         *
         * y/triangle -- raise/lower flower power
         * x/square -- outtake top
         * b/circle -- intake bottom
         * a/cross -- outtake bottom
         *
         * left_stick_x -- turn the turret left/right (fast) (if in manual mode)
         * left_stick_y --
         * right_stick_x -- turn the turret left/right (slow) (if in manual mode)
         * right_stick_y --
         *
         * ======================================================================
        */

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

        // adjust flower intake positioning (gamepad2)
        if(gamepad2.triangleWasPressed()){ // toggle the flower intake up and down
            if(flowerMode.equals("up")){ // toggle to down
                telemetry.speak("Go Flower Power!!");
                flowerMode = "down";
                flowerIntake.setPosition(flowerIntakeDown);
            }else{ // toggle to up
                flowerMode = "up";
                flowerIntake.setPosition(flowerIntakeUp);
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

        // intake controls (gamepad2)
        if(gamepad2.right_trigger>0.05||gamepad2.left_trigger>0.05){
            if(gamepad2.right_trigger > 0.05){ // if gamepad2's right trigger is pressed, eat the nectar/pollen
                intakeMotor1.setPower(-gamepad2.right_trigger);
                intakeMotor2.setPower(-gamepad2.right_trigger);
                intakeMotor3.setPower(gamepad2.right_trigger);
            }else if(gamepad2.left_trigger > 0.05){ // if gamepad2's left trigger is pressed, spit out the nectar/pollen
                intakeMotor1.setPower(gamepad2.left_trigger);
                intakeMotor2.setPower(0.0); // stop the inner intake from destroying itself
                intakeMotor3.setPower(-gamepad2.left_trigger);
            }
        }else if(gamepad2.circle || gamepad2.square || gamepad2.cross){
            if(gamepad2.circle){ // power bottom in
                intakeMotor1.setPower(-1.0);
                intakeMotor2.setPower(0.0);
                intakeMotor3.setPower(0.0);
            }else if(gamepad2.square){ // power top out
                intakeMotor1.setPower(0.0);
                intakeMotor2.setPower(0.0);
                intakeMotor3.setPower(-1.0);
            }else if(gamepad2.cross){ // power bottom out
                intakeMotor1.setPower(1.0);
                intakeMotor2.setPower(0.0);
                intakeMotor3.setPower(0.0);
            }
        }else{ // otherwise, stop the intake
            intakeMotor1.setPower(0.0);
            intakeMotor2.setPower(0.0);
            intakeMotor3.setPower(0.0);
        }

        // adjust drivetrain velocity (gamepad1)
        if(gamepad1.dpadUpWasPressed()) robby.drivetrain.setMotorPower(robby.drivetrain.getMotorPower() + 0.1);
        else if(gamepad1.dpadDownWasPressed()) robby.drivetrain.setMotorPower(robby.drivetrain.getMotorPower() - 0.1);
        else if(gamepad1.dpadRightWasPressed()) robby.drivetrain.setMotorPower(robby.drivetrain.getMotorPower() + 0.01);
        else if(gamepad1.dpadLeftWasPressed()) robby.drivetrain.setMotorPower(robby.drivetrain.getMotorPower() - 0.01);

        // drivetrain controls (gamepad1)
        robby.drivetrain.drive(-gamepad1.left_stick_y, gamepad1.right_trigger - gamepad1.left_trigger, gamepad1.right_stick_x);

        // telemetry
        telemetry.addLine("ConnorBot Data");
        telemetry.addLine();
        telemetry.addData("Drive Power", robby.drivetrain.getMotorPower() * 100 + "%");
        telemetry.addLine();
        telemetry.addData("Flywheel Mode", flywheelMode);
        telemetry.addData("FlyV Target", flywheelVelocity + " tps");
        telemetry.addData("FlyV Real", flywheel.getVelocity() + " tps");
    }
}
