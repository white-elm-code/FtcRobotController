package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.I_Robot.Robot;

@Autonomous
public class Connor_Bot_Auto extends OpMode {

    Robot robby;

    private DcMotorEx intakeMotor1;
    private DcMotorEx intakeMotor2;

    private Servo intakeStopper;
    private String intakeStopperMode = "open";
    private double intakeStopperOpen = 1.0;
    private double intakeStopperClosed = 0.6;

    private Servo intakeDropper;
    private double intakeDropperDrop = 0.0;
    private double intakeDropperSecure = 1.0;

    private Servo leftShooterServo;
    private Servo rightShooterServo;

    // define the positions for the different ball sizes (works because the servos are roughly programmed on a 180 degree max rotation)
    private double rightShooterServoPollenPosition = 0.15;
    private double rightShooterServoNectarPosition = 0.39;
    private double leftShooterServoPollenPosition = 1.0 - rightShooterServoPollenPosition;
    private double leftShooterServoNectarPosition = 1.0 - rightShooterServoNectarPosition;

    private DcMotorEx flywheel;
    private String flywheelMode;
    private int flywheelVelocity;
    private int flywheelPollenVelocity = 1100;
    private int flywheelNectarVelocity = 1200;

    @Override
    public void init(){
        // create and initialize a new Robot class named Robby
        robby = new Robot("Robby", Robot.DrivetrainType.MECANUM, hardwareMap);
        robby.init();
        //robby.init("front_left_drive", "front_right_drive", "back_left_drive", "back_right_drive");
        // configure Robby's drivetrain
        robby.config("FORWARD", "REVERSE", "FORWARD", "REVERSE");
        robby.drivetrain.setMotorPower(1.0);

        // configure the intake motors
        intakeMotor1 = hardwareMap.get(DcMotorEx.class, "intake_motor_1"); // powers the front intake and the vertical intake
        intakeMotor2 = hardwareMap.get(DcMotorEx.class, "intake_motor_2"); // powers the inner flapper thingy

        // initialize the intake stopper
        intakeStopper = hardwareMap.get(Servo.class, "intake_stopper"); // stops balls from reaching the shooter
        intakeStopperMode = "open";
        intakeStopper.setPosition(intakeStopperOpen);

        // initialize the intake dropper
        intakeDropper = hardwareMap.get(Servo.class, "intake_dropper");
        intakeDropper.setPosition(intakeDropperSecure);
        intakeDropper.setPosition(intakeDropperDrop);

        // initialize the servos for the mixable shooter
        leftShooterServo = hardwareMap.get(Servo.class, "left_shooter_servo"); // powers the left shooter positioning servo
        rightShooterServo = hardwareMap.get(Servo.class, "right_shooter_servo"); // powers the right shooter positioning servo

        // initialize the flywheel
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setDirection(DcMotorEx.Direction.REVERSE);
        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        // set the shooter to a default position
        flywheelMode = "pollen";
        leftShooterServo.setPosition(leftShooterServoPollenPosition);
        rightShooterServo.setPosition(rightShooterServoPollenPosition);
        flywheelVelocity = flywheelPollenVelocity;

        // return ok
        telemetry.addLine("HTTPS 200 OK");
        telemetry.update();
    }

    @Override
    public void loop() {

        // gamepad1 controls the driving
        // gamepad2 controls the shooting and intake

        // adjust shooter positioning (gamepad2)
        if (gamepad2.aWasPressed()) { // toggle between pollen and nectar modes
            if (flywheelMode.equals("pollen")) { // toggle to nectar
                flywheelMode = "nectar";
                leftShooterServo.setPosition(leftShooterServoNectarPosition);
                rightShooterServo.setPosition(rightShooterServoNectarPosition);
                flywheelVelocity = flywheelNectarVelocity;
            } else { // toggle to pollen
                flywheelMode = "pollen";
                leftShooterServo.setPosition(leftShooterServoPollenPosition);
                rightShooterServo.setPosition(rightShooterServoPollenPosition);
                flywheelVelocity = flywheelPollenVelocity;
            }
        }

        // telemetry
        telemetry.addLine("ConnorBot Data");
        telemetry.addLine();
        telemetry.addData("Drive Power", robby.drivetrain.getMotorPower() * 100 + "%");
        telemetry.addLine();
        telemetry.addData("IntakeStopper Mode", intakeStopperMode);
        telemetry.addData("Flywheel Mode", flywheelMode);
        telemetry.addData("FlyV Target", flywheelVelocity + " tps");
        telemetry.addData("FlyV Real", flywheel.getVelocity() + " tps");
        telemetry.addLine("Odometry Pods");
        telemetry.update();
    }

    // intake functions
    public void startIntake(){
        intakeMotor1.setPower(-1.0);
        intakeMotor2.setPower(-1.0);
    }
    public void reverseIntake(){
        intakeMotor1.setPower(1.0);
        intakeMotor2.setPower(0.0);
    }
    public void stopIntake(){
        intakeMotor1.setPower(0.0);
        intakeMotor2.setPower(0.0);
    }

    // intake stopper functions
    public void openIntakeStopper() {
        intakeStopperMode = "open";
        intakeStopper.setPosition(intakeStopperOpen);
    }
    public void closeIntakeStopper(){
        intakeStopperMode = "closed";
        intakeStopper.setPosition(intakeStopperClosed);
    }

    // flywheel functions
    public void setFlywheelVelocity(int velocity){ // tps
        flywheelVelocity = velocity;
    }
    public void startFlywheel(){
        flywheel.setVelocity(flywheelVelocity);
    }
    public void stopFlywheel(){
        flywheel.setVelocity(0.0);
    }



}
