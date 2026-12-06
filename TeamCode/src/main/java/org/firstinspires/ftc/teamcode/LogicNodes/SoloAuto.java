package org.firstinspires.ftc.teamcode.LogicNodes;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Components.Chassis.Chassis;
import org.firstinspires.ftc.teamcode.Components.Intake.Intake;
import org.firstinspires.ftc.teamcode.Components.Intake.Ramp;
import org.firstinspires.ftc.teamcode.Components.Intake.Storage;
import org.firstinspires.ftc.teamcode.Components.Shooter.Shooter;

import org.firstinspires.ftc.teamcode.Robot.Node;
import org.firstinspires.ftc.teamcode.Robot.Pose2D;
import org.firstinspires.ftc.teamcode.Wrappers.Hardware;
import org.firstinspires.ftc.teamcode.Wrappers.Odo;

public class SoloAuto {
    boolean hasShot = false;
    public ElapsedTime globalTimer; public ElapsedTime timer;
    public Chassis chassis;
    public Shooter shooter;
    public Intake intake;
    public Odo odo;
    Node shoot, afterFirstShoot, beforeFlower1 ,garden,flower1,flower2,goingFlower1,goingFlower2,park,goingGarden,beforeFlower2, afterFlower2, beforeGarden, afterGarden;

    public static Pose2D[] shootPos = {
            new Pose2D(0, -875, 0),
            new Pose2D(400, -600,Math.PI*2/3+Math.PI),

    };
    public static Pose2D afterFirstShootPosition = new Pose2D(100,-800,-0.42);


    public static Pose2D beforeFlower1Position = new Pose2D( 1050 , -360 , -0.42);
    public static Pose2D beforeFlower2Position = new Pose2D( 1200 , -750 , 0.2);

    public static Pose2D beforeGardenPosition = new Pose2D( 250 , 0 , Math.PI+0.06);
    public static Pose2D gardenPos = new Pose2D(15,20,Math.PI+0.06);
    public static Pose2D goingFlower1Pos = new Pose2D(1040,-470,-Math.PI/2);
    public static Pose2D goingFlower2Pos = new Pose2D(3050,-1030,0);
    public static Pose2D flower1Pos =  new Pose2D(1040,-140,-Math.PI/2);
    public static Pose2D flower2Pos = new Pose2D(3110,-1020,0);
    public static Pose2D parkPos = new Pose2D(2850,-200,Math.PI/2);

    public static Pose2D afterGardenPosition = new Pose2D(200 , -100 , 0.2);

    public static Pose2D afterFlower2Position = new Pose2D(2700 , -800 , Math.PI+0.2);
    public Node currentNode;
    public SoloAuto(HardwareMap hardwareMap){
        Hardware.init(hardwareMap);

        globalTimer = new ElapsedTime();
        timer = new ElapsedTime();
        globalTimer.startTime();
        timer.startTime();

        chassis = new Chassis(Chassis.State.PID);
        shooter = new Shooter(Shooter.State.SHOOT);

        odo =new Odo();
        intake = new Intake();

        shoot = new Node("shoot");
        beforeGarden = new Node("beforeGarden");
        afterGarden=new Node("afterGarden");
        afterFirstShoot= new Node("afterFirstShoot");
        garden = new Node("garden");
        flower1 = new Node("flower1");
        flower2 = new Node("flower2");
        goingFlower1 = new Node("goingFlower1");
        goingFlower2 = new Node("goingFlower2");
        park = new Node("park");
        goingGarden = new Node("goingGarden");
        beforeFlower1 = new Node("beforeFlower1");
        beforeFlower2 = new Node("beforeFlower2");
        afterFlower2 = new Node("afterFlower2");
        currentNode = shoot;
        shoot.addConditions(
                ()->{
                    Chassis.kp=-0.004;
                    chassis.setTargetPosition(shootPos[Math.min(shoot.index,shootPos.length-1)]);
                    shooter.setState(Shooter.State.SHOOT);
                    if (!chassis.inPosition(60,60,0.1)) {intake.setState(Intake.State.REVERSE); timer.reset();}
                    else if (chassis.inPosition(30,30,0.1) && !hasShot && Math.abs(Odo.getVelX())<10 && Math.abs(Odo.getVelY())<10 && timer.seconds()>2) {
                        intake.setState(Intake.State.SHOOT);
                        hasShot = true;
                    }
                },
                ()->{
                    return intake.getState()!= Intake.State.SHOOT && hasShot;
                },
                new Node[]{beforeGarden,park}
        );

        beforeGarden.addConditions(
                ()->{
                    chassis.setTargetPosition(beforeGardenPosition);
                }
                ,
                ()->{
                    return chassis.inPosition(50 , 50 , 0.1);
                }
                ,
                new Node[]{garden}
        );

        garden.addConditions(
                ()->{
                    hasShot = false;
                    chassis.setTargetPosition(gardenPos);
                    intake.setState(Intake.State.INTAKE);
                    if (chassis.inPosition(350,350,0.11))Chassis.kp = -0.0009;
                    if (!chassis.inPosition(60,60,0.3))timer.reset();
                },
                ()->{
                    return (chassis.inPosition(60,60,0.3) && timer.seconds()>0.95) || intake.storage.getState() == Storage.State.READY_FOR_TRANSFER;
                },
                new Node[]{afterGarden}
        );

        afterGarden.addConditions(
                ()->{
                    chassis.setTargetPosition(afterGardenPosition);
                    intake.setState(Intake.State.INTAKE);
                }
                ,
                ()->{
                    return chassis.inPosition(200 , 200 , 0.1);
                }
                ,
                new Node[]{goingFlower2}
        );

        afterFirstShoot.addConditions(
                ()->{
                    chassis.setTargetPosition(afterFirstShootPosition);
                }
                ,
                ()->{
                    return chassis.inPosition(100 , 100 , 0.3);
                }
                ,
                new Node[]{beforeFlower1}

        );
        beforeFlower1.addConditions(
                ()->{
                    chassis.setTargetPosition(beforeFlower1Position);
                }
                ,
                ()->{
                    return chassis.inPosition(400 , 400 , 0.75);
                }
                ,
                new Node[]{goingFlower1}
        );
        beforeFlower2.addConditions(
                ()->{
                    chassis.setTargetPosition(beforeFlower2Position);
                }
                ,
                ()->{
                    return chassis.inPosition(200 , 200 , 0.2);
                }
                ,
                new Node[]{goingFlower2}
        );
        goingFlower1.addConditions(
                ()->{
                    timer.reset();
                    chassis.setTargetPosition(goingFlower1Pos);
                    intake.deployRamp();
                },
                ()->{
                    return intake.ramp.getState() == Ramp.State.DOWN && chassis.inPosition(100, 100 , 0.1);
                },
                new Node[]{flower1}
        );
        flower1.addConditions(
                ()->{
                    hasShot = false;
                    chassis.setTargetPosition(flower1Pos);
                    intake.setState(Intake.State.INTAKE);
                    if (chassis.inPosition(80,80,0.1))Chassis.kp = -0.0025;
                    else timer.reset();

                },
                ()->{
                    if ((chassis.inPosition(60,60,0.1) && timer.seconds()>2.7) || intake.storage.getState() == Storage.State.READY_FOR_TRANSFER){
                        timer.reset();
                        return true;
                    }
                    return false;
                },
                new Node[]{beforeFlower2}
        );

        goingFlower2.addConditions(
                ()->{
                    Chassis.kp = -0.004;
                    chassis.setTargetPosition(goingFlower2Pos);
                    intake.deployRamp();
                    if(chassis.inPosition(20, 20 , 0.1) && Math.abs(Odo.getVelX())<15 && Math.abs(Odo.getVelY())<15 && !hasShot) {
                        intake.setState(Intake.State.SHOOT);
                        hasShot = true;
                    }
                    else if (intake.getState()!= Intake.State.SHOOT)intake.setState(Intake.State.IDLE);

                },
                ()->{
                    return chassis.inPosition(40 , 40 , 0.1) && hasShot && intake.getState() == Intake.State.IDLE;
                },
                new Node[]{flower2 , park}
        );
        flower2.addConditions(
                ()->{
                    hasShot = false;
                    chassis.setTargetPosition(flower2Pos);
                    if (!chassis.inPosition(60,60,0.1) || Math.abs(Odo.getVelX())>45 || Math.abs(Odo.getVelY())>45){
                        timer.reset();
                        intake.setState(Intake.State.INTAKE);
                    }
                    else {Chassis.kp = -0.004;
                        if (Math.abs(Odo.getVelX())<45 && Math.abs(Odo.getVelY())<45){intake.intakeWhileShooting = true; intake.setState(Intake.State.SHOOT);}
                    }

                },
                ()->{
                    if (timer.seconds()>4){
                        timer.reset();
                        return true;
                    }
                    return false;
                    },
                new Node[]{afterFlower2}
        );

        afterFlower2.addConditions(
                ()->{
                    chassis.setTargetPosition(afterFlower2Position);
                    intake.setState(Intake.State.IDLE);
                }
                ,
                ()->{
                    return chassis.inPosition(50 , 50 , 0.1);
                }
                ,
                new Node[]{goingFlower1}
        );
        park.addConditions(
                ()->{
                    chassis.setTargetPosition(parkPos);
                    intake.setState(Intake.State.IDLE);
                },
                ()->{
                    return true;
                },
                new Node[]{park}
        );

        goingGarden.addConditions(
                ()->{
                    intake.intakeWhileShooting=false;
                    intake.retractRamp();
                    intake.setState(Intake.State.IDLE);
                },
                ()->{
                    return chassis.inPosition(200,200,0.1);
                },
                new Node[]{garden}
        );
    }
    public void update(){

        currentNode.run();
        chassis.update();
        intake.update();
        shooter.update();
        odo.update();

        if (globalTimer.seconds()>27.5 && currentNode!=park) currentNode = park;
        if (currentNode.transition()){
            currentNode = currentNode.next[Math.min(currentNode.index++,currentNode.next.length-1)];
        }
        }
}


