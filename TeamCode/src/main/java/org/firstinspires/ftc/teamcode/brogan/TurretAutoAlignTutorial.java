package org.firstinspires.ftc.teamcode.brogan;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.I_Robot.subsystems.aprilTagCam.AprilTagCam;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@Disabled
@TeleOp
public class TurretAutoAlignTutorial extends OpMode {

    private AprilTagCam aprilTagCam;
    private TurretMechanismTutorial turret = new TurretMechanismTutorial();

    double[] stepSizes = {0.1, 0.01, 0.001, 0.0001, 0.00001, 0.000001};
    int stepIndex = 1;

    @Override
    public void init(){
        aprilTagCam = new AprilTagCam(hardwareMap, telemetry);
        turret.init(hardwareMap);

        telemetry.addLine("Initialization Complete");
    }

    public void start(){
        turret.resetTimer();
    }

    @Override
    public void loop(){
        // vision logic
        aprilTagCam.update();
        AprilTagDetection id20 = aprilTagCam.getAprilTagSingleDetectionById(20);

        turret.update(id20);

        if(gamepad1.bWasPressed()) stepIndex = (stepIndex+1) % stepSizes.length;
        if(gamepad1.dpadLeftWasPressed()) turret.setKp(turret.getKp() - stepSizes[stepIndex]);
        if(gamepad1.dpadRightWasPressed()) turret.setKp(turret.getKp() + stepSizes[stepIndex]);
        if(gamepad1.dpadUpWasPressed()) turret.setKd(turret.getKd() + stepSizes[stepIndex]);
        if(gamepad1.dpadDownWasPressed()) turret.setKd(turret.getKd() - stepSizes[stepIndex]);

        if(id20!=null){
            telemetry.addData("Current Id", aprilTagCam);
        }else{
            telemetry.addLine("No tag detected.");
        }

        telemetry.addLine();
        telemetry.addData("Tuning P", ".7f (D-Pad L/R)", turret.getKp());
        telemetry.addData("Tuning D", ".7f (D-Pad U/D)", turret.getKd());
        telemetry.addData("Step Size", ".7f (B Button)", stepSizes[stepIndex]);
    }

}
