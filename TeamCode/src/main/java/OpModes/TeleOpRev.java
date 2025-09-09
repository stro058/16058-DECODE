package OpModes;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import Subsystems.Intake;
import dev.nextftc.core.commands.Command;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.extensions.pedro.PedroDriverControlled;
import dev.nextftc.ftc.Gamepads;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

@TeleOp(name = "stro")
public class TeleOpRev extends NextFTCOpMode {


    public TeleOpRev(){
        addComponents(
                new SubsystemComponent(Intake.INSTANCE),
                    BulkReadComponent.INSTANCE,
                    BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );

    }

    @Override
    public void onStartButtonPressed(){
        Command driverControlled = new PedroDriverControlled(
                Gamepads.gamepad1().leftStickY(),
                Gamepads.gamepad1().leftStickX(),
                Gamepads.gamepad1().rightStickX(),
                false
        );
        driverControlled.schedule();

        Gamepads.gamepad2().rightTrigger().greaterThan(0.1).whenBecomesTrue(Intake.INSTANCE.take(1));
    }
}
