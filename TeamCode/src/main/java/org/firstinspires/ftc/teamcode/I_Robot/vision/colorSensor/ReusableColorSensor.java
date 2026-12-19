package org.firstinspires.ftc.teamcode.I_Robot.vision.colorSensor;

import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class ReusableColorSensor {

    private ColorSensor sensor;

    // constructors
    public ReusableColorSensor (HardwareMap hwMap){
        sensor = hwMap.get(ColorSensor.class, "colorSensor");
    }
    public ReusableColorSensor (HardwareMap hwMap, String name){
        sensor = hwMap.get(ColorSensor.class, name);
    }

    // color getters
    public int red(){ return sensor.red(); }
    public int green(){ return sensor.green(); }
    public int blue(){ return sensor.blue(); }
    public int alpha(){ return sensor.alpha(); }

    // detect rgb values
    public RgbaHsvDetection getRgbaDetection(){
        return new RgbaHsvDetection(this);
    }

}