package org.firstinspires.ftc.teamcode.I_Robot.vision.colorSensor;

import androidx.annotation.NonNull;
import android.graphics.Color;

public class RgbaHsvDetection {

    // private variables
    private int red;
    private int green;
    private int blue;
    private int alpha;

    private double hue;
    private double saturation;
    private double value;

    // constructors
    public RgbaHsvDetection(ReusableColorSensor sensor){
        int a = sensor.alpha();
        if(a==0){ // prevents divide by 0 error
            this.red = this.green = this.blue = this.alpha = 0;
            this.hue = this.saturation = this.value = 0.0;
        }else{
            this.red = sensor.red();
            this.green = sensor.green();
            this.blue = sensor.blue();
            this.alpha = a;
            this.normalizeValues(); // normalize the values so they fall within 0-255
            float[] hsv = new float[3];
            Color.RGBToHSV(red, green, blue, hsv);
            this.hue = hsv[0];
            this.saturation = hsv[1];
            this.value = hsv[2];

        }
    }

    // getters
    public int red(){ return this.red; }
    public int green(){ return this.green; }
    public int blue(){ return this.blue; }
    public int alpha(){ return this.alpha; }

    public double hue(){ return this.hue; }
    public double saturation(){ return this.saturation; }
    public double value(){ return this.value; }

    private void normalizeValues(){
        this.red = (int) ( (this.red / (double) this.alpha ) * 255.0 );
        this.green = (int) ( (this.green / (double) this.alpha ) * 255.0 );
        this.blue = (int) ( (this.blue / (double) this.alpha ) * 255.0 );
    }

    @NonNull
    @Override
    public String toString() {
        return String.format(
                "RGBA: (%d, %d, %d, %d) \nHSV: (%.2f, %.2f, %.2f)",
                this.red, this.green, this.blue, this.alpha,
                this.hue, this.saturation, this.value
        );
    }

}
