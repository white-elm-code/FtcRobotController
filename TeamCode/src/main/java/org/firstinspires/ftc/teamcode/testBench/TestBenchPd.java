package org.firstinspires.ftc.teamcode.testBench;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.I_Robot.vision.AprilTagCam;
import org.firstinspires.ftc.teamcode.I_Robot.vision.colorSensor.ReusableColorSensor;
import org.firstinspires.ftc.teamcode.I_Robot.vision.colorSensor.RgbaHsvDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

@TeleOp
public class TestBenchPd extends OpMode {

    public AprilTagCam aprilTagCam;

    public Servo turretServo;

    public boolean hasLastError;
    public double kp;
    public double kd;
    public double currentPosition;
    public double targetPosition;
    public double targetAlignment;
    public double error;
    public double lastError;
    public double angleTolerance;
    public double maxPositionChange;
    private final ElapsedTime turretElapsedTimer = new ElapsedTime();

    public ReusableColorSensor colorSensor;
    public RgbaHsvDetection rgbaHsvDetection;
    public String detectedColor;

    @Override
    public void init(){
        // initialize the color sensor
        colorSensor = new ReusableColorSensor(hardwareMap);
        detectedColor = "----";

        // initialize the webcam
        aprilTagCam = new AprilTagCam("Auto Targeting Cam");
        aprilTagCam.init(hardwareMap, telemetry);

        // initialize the turret servo
        turretServo = hardwareMap.get(Servo.class, "turretServo");
        targetPosition = 0.5;
        currentPosition = 0.5;
        turretServo.setPosition(targetPosition);

        // servo variables
        hasLastError = false;
        kp = 0.001;
        kd = 0.000;
        lastError = 0;
        targetAlignment = 0.0;
        angleTolerance = 2.0;
        maxPositionChange = 0.3;

        telemetry.addLine("HTTP: 200 OK");
        telemetry.update();
    }

    public void start(){
        turretElapsedTimer.reset();
    }

    @Override
    public void loop(){

        // detect color
        rgbaHsvDetection = colorSensor.getRgbaDetection();
        if(rgbaHsvDetection.alpha() > 0.15 && rgbaHsvDetection.saturation() > 0.45 && rgbaHsvDetection.value() > 0.20){
            double dhue = rgbaHsvDetection.hue();
            if (dhue <= 20 || 340 <= dhue) {
                detectedColor = "RED";
            } else if (35 <= dhue && dhue <= 75) {
                detectedColor = "YELLOW";
            } else if (190 <= dhue && dhue <= 250) {
                detectedColor = "BLUE";
            } else {
                detectedColor = "----";
            }
        }else detectedColor = "----";

        aprilTagCam.update();
        AprilTagSingleDetection id586 = aprilTagCam.getAprilTagSingleDetectionById(586);
        updateTurretPosition(id586);

        telemetry.addLine(String.format("Target: %s", targetPosition));
        telemetry.addLine(rgbaHsvDetection.toString());
        telemetry.addLine("Detected color: " + detectedColor);
        telemetry.addLine("Is tag id586 detected: " + (Boolean.toString(id586 != null)));
        aprilTagCam.displayDetectionTelemetry(id586);

        // telemetry auto updates
    }

    public void updateTurretPosition(AprilTagDetection currentId){
        double deltaTime = turretElapsedTimer.seconds();
        turretElapsedTimer.reset();

        if(currentId == null || currentId.ftcPose == null){
            lastError = 0;
            hasLastError = false;
            return;
        }

        double error = targetAlignment - currentId.ftcPose.bearing;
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
