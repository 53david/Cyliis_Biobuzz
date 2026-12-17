package org.firstinspires.ftc.teamcode.Wrappers;

import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.RADIANS;
import static org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.MM;

import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.pp;

import com.acmerobotics.dashboard.config.Config;


import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.firstinspires.ftc.teamcode.Components.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Math.LowPassFilter;

import java.lang.Math;

@Config
public class Odo {
    public static double heading,x ,y, xVelocity, yVelocity, predictedX, predictedY,offsetX = 0,offsetY = 0,prevX = 0, prevY = 0, prevVelX = 0, prevVelY = 0,angularVelocity = 0;
    public Odo(){
        pp.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.REVERSED , org.firstinspires.ftc.teamcode.Wrappers.GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pp.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pp.setOffsets(114.113 ,0.12, DistanceUnit.MM);

    }
    public static double targetX = 0, targetY =0;
    public static double getHeading() {
        return heading;
    }
    public static double getX(){
        return predictedX;
    }
    public static double getY() {
        return predictedY;
    }
    public static double getRawX(){
        return pp.getPosX(MM);
    }
    public static double getRawY(){
        return pp.getPosY(MM);
    }
    public static double getVelX(){
        return xVelocity;
    }
    public static double getVelY(){
        return yVelocity;
    }

    public void reset() {
        offsetX = 0; offsetY = 0;
        pp.setPosition(new Pose2D(MM,0,0,RADIANS,0));
    }
    public static double filterParameter = 0.8;
    private static final LowPassFilter xVelocityFilter = new LowPassFilter(filterParameter, 0);
    private static final LowPassFilter yVelocityFilter = new LowPassFilter(filterParameter, 0);


    public static double xDeceleration = 100 * 20 , yDeceleration = 150 * 20;
    public static double xRobotVelocity, yRobotVelocity;
    public static double forwardGlide, lateralGlide;
    public static double xGlide, yGlide;


    private static void updateGlide(){

        xRobotVelocity = xVelocity * Math.cos(-heading) - yVelocity * Math.sin(-heading);
        yRobotVelocity = xVelocity * Math.sin(-heading) + yVelocity * Math.cos(-heading);

        forwardGlide = Math.signum(xRobotVelocity) * xRobotVelocity * xRobotVelocity / (2.0 * xDeceleration);
        lateralGlide = Math.signum(yRobotVelocity) * yRobotVelocity * yRobotVelocity / (2.0 * yDeceleration);

        xGlide = forwardGlide * Math.cos(heading) - lateralGlide * Math.sin(heading);
        yGlide = forwardGlide * Math.sin(heading) + lateralGlide * Math.cos(heading);
    }
    public static double avgVel(){
        return Math.hypot(pp.getVelX(MM),pp.getVelY(MM));
    }

    public void setPosition(org.firstinspires.ftc.teamcode.Robot.Pose2D pose2D){
        pp.setPosX(pose2D.x,MM);
        pp.setPosY(pose2D.y,MM);
        pp.setHeading(pose2D.heading,RADIANS);
    }
    public void setPosition(double posX,double posY,double h){
        pp.setPosX(posX,MM);
        pp.setPosY(posY,MM);
        pp.setHeading(h,RADIANS);
    }
    public void update(){
        pp.update();
        angularVelocity = pp.getHeadingVelocity(UnnormalizedAngleUnit.RADIANS);
        heading=pp.getHeading(RADIANS);
        x=pp.getPosX(MM) + offsetX;
        y=pp.getPosY(MM) + offsetY;
        xVelocity = xVelocityFilter.getValue(pp.getVelocity().getX(MM));
        yVelocity = yVelocityFilter.getValue(pp.getVelocity().getY(MM));
        updateGlide();
        predictedX = x + xGlide;
        predictedY = y + yGlide;
        prevX = x;
        prevY = y;
        prevVelX = xVelocity;
        prevVelY = yVelocity;

    }
}