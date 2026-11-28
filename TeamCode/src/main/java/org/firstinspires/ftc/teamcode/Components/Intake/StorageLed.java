package org.firstinspires.ftc.teamcode.Components.Intake;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;

import org.firstinspires.ftc.teamcode.Wrappers.Hardware;
@Config
public class StorageLed {
    ServoImplEx led;
    public static double shootPos = 0.7,readyForTransferPos = 0.302,idlePos=0.5;

    public enum State{
        SHOOT(shootPos),
        READY_FOR_TRANSFER(readyForTransferPos),
        IDLE(idlePos);
        double position;
        State(double position){
            this.position = position;
        }
    }
    State state;
    public StorageLed(){
        led = Hardware.ssh6;
        led.setPwmRange(new PwmControl.PwmRange(500,2500));
    }
    public void update(){
        updatePositions();
        updateState();
        updateHardware();
    }
    public void updateState(){
        switch (state){
            case SHOOT:
            case IDLE:
            case READY_FOR_TRANSFER:
                break;
        }
    }
    public void updateHardware(){
        led.setPosition(state.position);
    }
    public void updatePositions(){
        State.SHOOT.position = shootPos;
        State.IDLE.position = idlePos;
        State.READY_FOR_TRANSFER.position = readyForTransferPos;
    }
    public void setState(State state){
        this.state = state;
    }
    public State getState(){
        return state;
    }
}
