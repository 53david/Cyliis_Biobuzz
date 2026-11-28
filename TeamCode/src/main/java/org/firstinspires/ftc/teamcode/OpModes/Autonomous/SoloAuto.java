package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.Voltage;
import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.k;
import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.x;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Components.Chassis.Chassis;
import org.firstinspires.ftc.teamcode.Wrappers.Odo;

@Autonomous
public class SoloAuto extends LinearOpMode {
    boolean init = false;
    VoltageSensor voltageSensor;
    org.firstinspires.ftc.teamcode.LogicNodes.SoloAuto soloAuto;
    @Override
    public void runOpMode(){
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        soloAuto = new org.firstinspires.ftc.teamcode.LogicNodes.SoloAuto(hardwareMap);
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
        while (opModeInInit()){
            if (!init){soloAuto.odo.setPosition(0,-875,0);init = true;}
            soloAuto.globalTimer.reset();
            soloAuto.timer.reset();
            soloAuto.odo.update();
            soloAuto.shooter.hood.update();
            telemetry.addData("X", Odo.getX());
            telemetry.addData("Y", Odo.getY());
            telemetry.addData("Heading", Odo.getHeading());
            telemetry.update();
        }
        waitForStart();
        while (opModeIsActive()){
            double currentVoltage = voltageSensor.getVoltage();
            Voltage = x / (currentVoltage * k);
            soloAuto.update();

            //telemetry.addData("ajsdjk",soloAuto.shooter.flyWheel.isReady());
            //telemetry.addData("alskdjhud2",soloAuto.shooter.flyWheel.getVelocity());
            //telemetry.addData("alskdjhud3",soloAuto.shooter.flyWheel.getTargetVelocity());
            telemetry.addData("Current Node", soloAuto.currentNode.getName());

            telemetry.addData("Kp", Chassis.kp);
            telemetry.addData("targetPos X",soloAuto.chassis.targetX);
            telemetry.addData("targetPos Y",soloAuto.chassis.targetY);

            telemetry.addData("X", Odo.getX());
            telemetry.addData("Y", Odo.getY());
            telemetry.addData("Heading", Odo.getHeading());

            telemetry.addData("xPower" , soloAuto.chassis.x);
            telemetry.addData("yPower" , soloAuto.chassis.y);
            telemetry.update();
        }
    }
}
