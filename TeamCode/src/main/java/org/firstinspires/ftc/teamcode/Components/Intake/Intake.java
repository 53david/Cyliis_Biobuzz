package org.firstinspires.ftc.teamcode.Components.Intake;

import static org.firstinspires.ftc.teamcode.Wrappers.Hardware.gm1;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.util.ElapsedTime;
@Config
public class Intake {
    public boolean intakeWhileShooting = false;
    ElapsedTime timer, storageTimer;
    public ActiveIntake activeIntake;
    public StorageLed led;
    public static double storageThreshold =0.25;
    public Transfer transfer;
    public Pitch pitch;
    public Storage storage;
    public Ramp ramp;
    public enum State{
        IDLE,
        REVERSE,
        INTAKE,
        SHOOT(IDLE);
        State nextState;
        State(State nextState){
            this.nextState = nextState;
        }
        State(){
            this.nextState = this;
        }
    }
    public State state;
    public Intake(){
        state = State.IDLE;
        timer = new ElapsedTime();
        storageTimer = new ElapsedTime();
        activeIntake = new ActiveIntake();
        transfer = new Transfer();
        pitch = new Pitch();
        storage = new Storage();
        ramp = new Ramp();
        led = new StorageLed();
    }
    public void update(){
        stateUpdate();
        activeIntake.update();
        transfer.update();
        pitch.update();
        storage.update();
        ramp.update();
        led.update();
    }
    public void stateUpdate(){
        switch (state){
            case IDLE:
                activeIntake.setState(ActiveIntake.State.IDLE);
                if(storageTimer.seconds()<storageThreshold && storage.getState()!= Storage.State.READY_FOR_TRANSFER) transfer.setState(Transfer.State.ACTIVE);
                    else transfer.setState(Transfer.State.IDLE);
                if (transfer.getState() == Transfer.State.IDLE)timer.reset();
                pitch.setState(Pitch.State.IDLE);
                break;
            case INTAKE:
                storageTimer.reset();
                timer.reset();
                activeIntake.setState(ActiveIntake.State.INTAKE);
                if (!Pitch.isOptimal()) transfer.setState(Transfer.State.IDLE);
                else transfer.setState(Transfer.State.ACTIVE);
                pitch.setState(Pitch.State.IDLE);
                break;
            case REVERSE:
                activeIntake.setState(ActiveIntake.State.REVERSE);
                transfer.setState(Transfer.State.IDLE);
                pitch.setState(Pitch.State.IDLE); timer.reset();
                break;
            case SHOOT:
                led.setState(StorageLed.State.SHOOT);
                if (pitch.getState() != Pitch.State.SHOOT) {transfer.setState(Transfer.State.IDLE); timer.reset();}
                else if (pitch.getState() == Pitch.State.SHOOT) {transfer.setState(Transfer.State.SHOOT);}
                if (timer.seconds()>0.75 && !gm1.a) state = state.nextState;
                if (pitch.getState() != Pitch.State.GOING_SHOOT && pitch.getState()!= Pitch.State.SHOOT) pitch.setState(Pitch.State.GOING_SHOOT);
                if (gm1.right_bumper || intakeWhileShooting)activeIntake.setState(ActiveIntake.State.SHOOT);
                else activeIntake.setState(ActiveIntake.State.IDLE);
                break;
        }
        if (storage.getState()== Storage.State.READY_FOR_TRANSFER && state != State.SHOOT){
            transfer.setState(Transfer.State.IDLE);
            led.setState(StorageLed.State.READY_FOR_TRANSFER);
            if (pitch.getState() != Pitch.State.GOING_SHOOT && pitch.getState()!= Pitch.State.SHOOT)
                pitch.setState(Pitch.State.GOING_SHOOT);
        }
        else if (state!=State.SHOOT && storage.getState()!= Storage.State.READY_FOR_TRANSFER) led.setState(StorageLed.State.IDLE);

    }
    public void setState(State state){
        this.state = state;
    }
    public State getState(){
        return state;
    }
    public void deployRamp(){
        if (ramp.getState() != Ramp.State.GOING_DOWN && ramp.getState() != Ramp.State.DOWN)
            ramp.setState(Ramp.State.GOING_DOWN);

    }
    public void retractRamp(){
        if (ramp.getState() != Ramp.State.GOING_UP && ramp.getState() != Ramp.State.UP)
            ramp.setState(Ramp.State.GOING_UP);

    }
}
