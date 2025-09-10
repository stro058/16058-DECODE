package Subsystems;


import dev.nextftc.core.commands.Command;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.hardware.impl.MotorEx;
import dev.nextftc.hardware.powerable.SetPower;

public class Intake implements Subsystem {

    public static final Intake INSTANCE = new Intake();
    private Intake(){}


    MotorEx intake = new MotorEx("Pindurar");

    public Command take(double power) {return new SetPower(intake, power).requires(this);}
    public Command realese(double power) {return new SetPower(intake, power).requires(this);}
    public Command stop = new InstantCommand(new SetPower(intake,0)).requires(this);


    @Override
    public void initialize() {
    }
}
