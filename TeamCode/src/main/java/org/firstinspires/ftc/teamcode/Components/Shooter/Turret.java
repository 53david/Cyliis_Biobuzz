package org.firstinspires.ftc.teamcode.Components.Shooter;

import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.pp;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.firstinspires.ftc.teamcode.Math.LowPassFilter;
import org.firstinspires.ftc.teamcode.Math.ShooterCalculator;
import org.firstinspires.ftc.teamcode.Wrappers.Hardware;
import org.firstinspires.ftc.teamcode.Wrappers.Odo;

@Config
public class Turret {
    public static double x = 0;
    public static double k = 0.035;
    ServoImplEx servo1,servo2;
    public static double minAngleLimit = 0.058, maxAngleLimit = 0.937;
    public static double redX = 1200,redY = -1300;
    public static double offsetUpX = 850, offsetDownX = 0;
    public static double offsetUpY = 0, offsetDownY = 0;
    public double targetAngle = 0,rAngle = 0;
    public double targetPosition = 0.5;
    public boolean pause = false;
    public double maxAngle = Math.toRadians(405.715);
    public static double dx = 0, tx =0;
    public static double dy = 0, ty = 0;
    ElapsedTime timer;
    double prevPosition=0;
    public enum HiveState{
        UP(offsetUpX,offsetUpY),
        DOWN(offsetDownX,offsetDownY);
        double offsetX, offsetY;
        HiveState(double offsetX,double offsetY){
            this.offsetX = offsetX;
            this.offsetY = offsetY;
        }
    }

    public static HiveState hiveState = HiveState.UP;
    public Turret() {

        timer=new ElapsedTime();
        timer.startTime();
        servo1 = Hardware.ssh3;
        servo2 = Hardware.ssh4;

        servo1.setDirection(Servo.Direction.REVERSE);
        servo2.setDirection(Servo.Direction.REVERSE);

        servo1.setPwmRange(new PwmControl.PwmRange(500,2500));
        servo2.setPwmRange(new PwmControl.PwmRange(500,2500));

    }
    public void update() {
        updateState();
        updateTargetPos();
        updateAngle();
        updateServosPosition();

    }

    private void updateServosPosition() {
        if (pause){
            servo1.setPosition(0.5);
            servo2.setPosition(0.5);
            return;
        }
        rAngle = targetAngle;
        rAngle -= pp.getHeading(AngleUnit.RADIANS);
        rAngle = normalizeRadians(rAngle);
        rAngle /= maxAngle;
        rAngle += minAngleLimit;
        targetPosition = rAngle;

        targetPosition = Math.max(minAngleLimit, targetPosition);
        targetPosition = Math.min(maxAngleLimit, targetPosition);

        if(Math.abs(prevPosition-targetPosition)>0.5 && timer.seconds()>0.35){timer.reset();
        servo1.setPosition(targetPosition + x);
        servo2.setPosition(targetPosition - x);
        }
        else if(Math.abs(prevPosition-targetPosition)<=0.5){
            servo1.setPosition(targetPosition + x);
            servo2.setPosition(targetPosition - x);
        }

        prevPosition=targetPosition;

    }
    private void updateAngle() {
        if (hiveState == HiveState.UP) {
            dx = (redX + hiveState.offsetX - 60) - ShooterCalculator.x;
            dy = (redY + hiveState.offsetY) - ShooterCalculator.y;
        }
        else {
            dx = (redX + hiveState.offsetX + 60) - ShooterCalculator.x;
            dy = (redY + hiveState.offsetY) - ShooterCalculator.y;
        }
        targetAngle = Math.atan2(dy, dx);

    }
    public void updateState(){
        if (Odo.getX() > 1680) hiveState=HiveState.UP;
        else hiveState = HiveState.DOWN;
    }
    public void updateTargetPos(){
        HiveState.UP.offsetX = offsetUpX;
        HiveState.UP.offsetY = offsetUpY;
        HiveState.DOWN.offsetX = offsetDownX;
        HiveState.DOWN.offsetY = offsetDownY;
    }
    private double normalizeRadians(double angle) {
        angle %= (2.0 * Math.PI);
        if (angle < 0) angle += (2.0 * Math.PI);
        return angle;

    }
    public HiveState getHiveState(){
        return hiveState;
    }
    public static double getTargetX(){
        return redX + hiveState.offsetX;
    }

    public static double getTargetY(){
        return redY;
    }
}