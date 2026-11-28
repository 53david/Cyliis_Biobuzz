package org.firstinspires.ftc.teamcode.OpModes.TestOpModes;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Components.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Math.ShooterCalculator;
import org.firstinspires.ftc.teamcode.Wrappers.Hardware;
import org.firstinspires.ftc.teamcode.Wrappers.Odo;

@Config
@TeleOp
public class TurretTest extends LinearOpMode {
    public static double x = 0;
    Turret turret;
    Odo odo;
    @Override
    public void runOpMode() throws InterruptedException{
        Hardware.init(hardwareMap);
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        Hardware.ssh3.setPwmRange(new PwmControl.PwmRange(500,2500));
        Hardware.ssh4.setPwmRange(new PwmControl.PwmRange(500,2500));
        Hardware.ssh3.setDirection(Servo.Direction.REVERSE);
        Hardware.ssh4.setDirection(Servo.Direction.REVERSE);
        turret = new Turret();
        odo = new Odo();
        waitForStart();
        while (opModeIsActive()){

            Hardware.ssh3.setPosition(x);
            Hardware.ssh4.setPosition(x);
            //0.503
            telemetry.addData("X",Odo.getX());
            telemetry.addData("Y",Odo.getY());
            telemetry.addData("H",Odo.getHeading());
            telemetry.addData("pos",turret.targetPosition);
            telemetry.addData("angle",turret.rAngle);
            telemetry.addData("x", ShooterCalculator.x);
            telemetry.addData("y", ShooterCalculator.y);
            telemetry.update();

        }
    }
}
