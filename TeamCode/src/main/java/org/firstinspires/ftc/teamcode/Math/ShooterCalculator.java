package org.firstinspires.ftc.teamcode.Math;

import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.pp;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Components.Shooter.Flywheel;
import org.firstinspires.ftc.teamcode.Components.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Wrappers.Odo;
@Config
public class ShooterCalculator {
    ElapsedTime timer;
    public static double[]v = {
            1440,
            1440,
            1440,
            1440,
            1440,
            1460,
            1485,
            1470,
            1480,
            1500,
            1520,
            1560,
            1560,
            1600,
            1600,
            1620,
            1620,
            1620,
    };

    public static double[]h = {
            0,
            0,
            0,
            0,
            0.005,
            0.03,
            0.1,
            0.1,
            0.12,
            0.13,
            0.145,
            0.15,
            0.15,
            0.167,
            0.175,
            0.2,
            0.33,
            0.33,
            0.33,

    };
    public double targetX = 0,targetY = 0;
    public static double ax = 0, ay = 0, t = 0.3,lt = 0,distance = 1,x,y;
    public ShooterCalculator(){
        timer = new ElapsedTime();
        timer.startTime();
        timer.reset();
    }
    public void update(){


       // hoodAngle = Math.PI/2 - (getHoodAngle() * Math.PI*2) * 3 - 5 * Math.PI/180;

       // ax = (Odo.xRobotVelocity-Odo.prevVelX)/lt;
        //ay = (Odo.yRobotVelocity-Odo.prevVelY)/lt;

        targetX = Turret.getTargetX();
        targetY = Turret.getTargetY();

        x = pp.getPosX(DistanceUnit.MM) + pp.getVelX(DistanceUnit.MM) * t;
        y = pp.getPosY(DistanceUnit.MM) + pp.getVelY(DistanceUnit.MM) * t;

        distance = Math.sqrt((targetX - x)*(targetX - x) + (targetY - y)*(targetY - y));
       // t = distance/((Flywheel.getAngularVelocity() * 72) * Math.cos(hoodAngle));


    }
    public static double getTime(){
        return t;
    }
    public static double getDistance(){
        return distance;
    }
    public static double getAccX(){
        return ax;
    }
    public static double getAccY(){
        return ay;
    }
    public static double getVelocity(){
        if (distance<=300) distance = 300;
        int i= Math.min((int) (distance/100-3),v.length-1);
        return v[i] + (v[Math.min(i+1,v.length-1)]-v[i]) * (distance % 100/100);
    }
    public static double getHoodAngle(){
        if (distance<=300) distance = 300;
        int i= Math.min((int) (distance/100-3),h.length-1);
        return h[i] + (h[Math.min(i+1,h.length-1)]-h[i]) * (distance % 100/100);
    }

}
