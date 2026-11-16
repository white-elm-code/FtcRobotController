package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.I_Robot.Robot;

@TeleOp
public class Tuning extends OpMode {

    // these are the class's variables for the different subsystems
    Robot robby;

    private DcMotorEx leftPod;
    private DcMotorEx rightPod;
    private DcMotorEx strafePod;

    @Override
    public void init(){
        leftPod = hardwareMap.get(DcMotorEx.class, "front_left_drive");
        rightPod = hardwareMap.get(DcMotorEx.class, "back_right_drive");
        strafePod = hardwareMap.get(DcMotorEx.class, "back_left_drive");

        leftPod.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightPod.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        strafePod.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        leftPod.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightPod.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        strafePod.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    }

    @Override
    public void loop(){
        // telemetry
        telemetry.addLine("ConnorBot Data");
        telemetry.addLine();
        telemetry.addLine("Odometry Pods");
        telemetry.addData("Left", leftPod.getCurrentPosition());
        telemetry.addData("Right", rightPod.getCurrentPosition());
        telemetry.addData("Strafe", strafePod.getCurrentPosition());
        telemetry.update();
    }
}
