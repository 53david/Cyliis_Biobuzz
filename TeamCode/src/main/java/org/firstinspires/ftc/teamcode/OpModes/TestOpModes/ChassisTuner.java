package org.firstinspires.ftc.teamcode.OpModes.TestOpModes;


import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Components.Chassis.Chassis;
import org.firstinspires.ftc.teamcode.Wrappers.Hardware;
import org.firstinspires.ftc.teamcode.Wrappers.Odo;
@Config
@TeleOp
public class ChassisTuner extends LinearOpMode {
    Chassis chassis;
    public static double x,y,heading;
    Odo odo;
    @Override
    public void runOpMode() throws InterruptedException{
        Hardware.init(hardwareMap);
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        chassis = new Chassis(Chassis.State.PID);
        odo = new Odo();
        odo.reset();
        waitForStart();
        while(opModeIsActive()){
            chassis.update();
            odo.update();
            chassis.setTargetPosition(x,y,Math.toRadians(heading));
            telemetry.addData("X",Odo.getX());
            telemetry.addData("Target X",chassis.targetX);
            telemetry.addData("Y",Odo.getY());
            telemetry.addData("Target Y",chassis.targetY);
            telemetry.addData("Heading",Odo.getHeading());
            telemetry.update();
        }
    }
}