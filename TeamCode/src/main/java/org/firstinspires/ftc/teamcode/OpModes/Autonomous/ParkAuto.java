package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.Voltage;
import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.k;
import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.x;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Wrappers.Odo;

@Autonomous
public class ParkAuto extends LinearOpMode {
    org.firstinspires.ftc.teamcode.LogicNodes.ParkAuto parkAuto;
    VoltageSensor voltageSensor;
    boolean init = false;
    @Override
    public void runOpMode(){
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        parkAuto = new org.firstinspires.ftc.teamcode.LogicNodes.ParkAuto(hardwareMap);
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
        while (opModeInInit()){
            if (!init){parkAuto.odo.setPosition(3220,-680,Math.PI);init = true;}
            parkAuto.globalTimer.reset();
            parkAuto.odo.update();
            parkAuto.shooter.turret.update();
            telemetry.addData("X", Odo.getX());
            telemetry.addData("Y", Odo.getY());
            telemetry.addData("Heading", Odo.getHeading());
            telemetry.update();
        }
        waitForStart();
        while (opModeIsActive()){
            double currentVoltage = voltageSensor.getVoltage();
            Voltage = x / (currentVoltage * k);
            parkAuto.update();
            telemetry.addData("Current Node", parkAuto.currentNode.getName());
            telemetry.addData("X", Odo.getX());
            telemetry.addData("Y", Odo.getY());
            telemetry.addData("Heading", Odo.getHeading());
            telemetry.update();
        }
    }
}
