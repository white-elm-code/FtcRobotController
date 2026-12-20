package org.firstinspires.ftc.teamcode.testBench;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.I_Robot.turret.Turret;
import org.firstinspires.ftc.teamcode.I_Robot.vision.AprilTagCam;
import org.firstinspires.ftc.teamcode.I_Robot.vision.colorSensor.ReusableColorSensor;
import org.firstinspires.ftc.teamcode.I_Robot.vision.colorSensor.RgbaHsvDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

@TeleOp
public class TestBenchPd extends OpMode {

    public AprilTagCam aprilTagCam;

    public Turret turret;

    public ReusableColorSensor colorSensor;
    public RgbaHsvDetection rgbaHsvDetection;
    public String detectedColor;

    public boolean isUpdatingKp = true;
    public boolean hasUpdatedK = false;

    @Override
    public void init(){
        // initialize the color sensor
        colorSensor = new ReusableColorSensor(hardwareMap);
        detectedColor = "----";

        // initialize the webcam
        aprilTagCam = new AprilTagCam("Auto Targeting Cam");
        aprilTagCam.init(hardwareMap, telemetry);

        // initialize the turret
        turret = new Turret();
        turret.init(hardwareMap, telemetry);
        turret.setPosition(0.5);

        telemetry.addLine("HTTP: 200 OK");
        telemetry.update();
    }

    public void start(){
        turret.resetTimer();
    }

    @Override
    public void loop(){

        // detect color
        rgbaHsvDetection = colorSensor.getRgbaDetection();
        if(rgbaHsvDetection.alpha() > 0.15 && rgbaHsvDetection.saturation() > 0.45 && rgbaHsvDetection.value() > 0.20){
            double dhue = rgbaHsvDetection.hue();
            if (dhue <= 20 || 340 <= dhue) {
                detectedColor = "RED";
                if(!hasUpdatedK){
                    if(isUpdatingKp) turret.incKp(0.0001);
                    else turret.incKd(0.0001);
                }
                hasUpdatedK = true;
            } else if (35 <= dhue && dhue <= 75) {
                detectedColor = "YELLOW";
                if(!hasUpdatedK) isUpdatingKp = !isUpdatingKp;
                hasUpdatedK = true;
            } else if (190 <= dhue && dhue <= 250) {
                detectedColor = "BLUE";
                if(!hasUpdatedK){
                    if(isUpdatingKp) turret.incKp(-0.0001);
                    else turret.incKd(-0.0001);
                }
                hasUpdatedK = true;
            } else {
                detectedColor = "----";
                hasUpdatedK = false;
            }
        }else {
            detectedColor = "----";
            hasUpdatedK = false;
        }

        aprilTagCam.update();
        AprilTagSingleDetection id586 = aprilTagCam.getAprilTagSingleDetectionById(586);
        turret.update(id586);

        telemetry.addLine(String.format("isUpdating: %s", (isUpdatingKp)?"kp":"kd"));
        telemetry.addLine(String.format("kP: %s", turret.getKp()));
        telemetry.addLine(String.format("kD: %s", turret.getKd()));
        telemetry.addLine(rgbaHsvDetection.toString());
        telemetry.addLine("Detected color: " + detectedColor);
        telemetry.addLine("Is tag id586 detected: " + (Boolean.toString(id586 != null)));
        aprilTagCam.displayDetectionTelemetry(id586);

    }
}
