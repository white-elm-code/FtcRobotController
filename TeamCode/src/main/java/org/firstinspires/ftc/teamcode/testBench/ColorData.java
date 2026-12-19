package org.firstinspires.ftc.teamcode.testBench;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.I_Robot.vision.colorSensor.ReusableColorSensor;
import org.firstinspires.ftc.teamcode.I_Robot.vision.colorSensor.RgbaHsvDetection;

@TeleOp
public class ColorData extends OpMode {

    public Servo turretServo;

    public ReusableColorSensor colorSensor;
    public RgbaHsvDetection rgbaHsvDetection;
    public String detectedColor;

    @Override
    public void init(){
        // initialize the color sensor
        colorSensor = new ReusableColorSensor(hardwareMap);

        telemetry.addLine("HTTP: 200 OK");
        telemetry.update();
    }

    @Override
    public void loop(){

        // detect color
        rgbaHsvDetection = colorSensor.getRgbaDetection();
        double dhue = rgbaHsvDetection.hue();
        if(dhue<=20 || 340<=dhue){
            detectedColor = "RED";
        }else if(35<=dhue && dhue<=75){
            detectedColor = "YELLOW";
        }else if(190<=dhue && dhue<=250){
            detectedColor = "BLUE";
        }else{
            detectedColor = "----";
        }

        telemetry.addLine(rgbaHsvDetection.toString());
        telemetry.addLine("Detected color: " + detectedColor);
        telemetry.update();
    }

}
