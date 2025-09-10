package OpenCv;

import android.widget.Switch;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.openftc.apriltag.AprilTagDetection;
import org.openftc.easyopencv.OpenCvCamera;
import org.openftc.easyopencv.OpenCvCameraFactory;
import org.openftc.easyopencv.OpenCvCameraRotation;
import org.openftc.easyopencv.OpenCvWebcam;

import java.util.ArrayList;

import OpenCv.detect;
import Subsystems.Intake;
import dev.nextftc.core.commands.conditionals.SwitchCommand;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;


@Autonomous(name = "doido")
public class autonomo extends NextFTCOpMode {


    public autonomo(){
        addComponents(
                new SubsystemComponent(Intake.INSTANCE),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );
    }
    private OpenCvCamera camera;
    private detect detect;



    static final double FEET_PER_METER = 3.28084;
    double fx = 578.272;
    double fy = 578.272;
    double cx = 402.145;
    double cy = 221.506;
    double tagsize = 0.15;

    int pos1 = 21;
    int pos2 = 22;
    int pos3 = 23;

    AprilTagDetection tagOfInterest = null;
    private int detectedTagId = 21; // Valor padrão

    @Override
    public void runOpMode()
    {
        int cameraMonitorViewId = hardwareMap.appContext.getResources().getIdentifier("cameraMonitorViewId", "id", hardwareMap.appContext.getPackageName());
        camera = OpenCvCameraFactory.getInstance().createWebcam(hardwareMap.get(WebcamName.class, "Webcam 1"), cameraMonitorViewId);
        detect = new detect(tagsize, fx, fy, cx, cy);



        camera.setPipeline(detect);
        camera.openCameraDeviceAsync(new OpenCvCamera.AsyncCameraOpenListener()
        {
            @Override
            public void onOpened() {
                if (camera instanceof OpenCvWebcam) {
                    OpenCvWebcam webcam = (OpenCvWebcam) camera;
                    webcam.startStreaming(800, 448, OpenCvCameraRotation.UPRIGHT, OpenCvWebcam.StreamFormat.MJPEG);
                } else {
                    camera.startStreaming(800, 448, OpenCvCameraRotation.UPRIGHT);
                }
            }

            @Override
            public void onError(int errorCode) {
                telemetry.addData("Erro Câmera", errorCode);
                telemetry.update();
            }
        });

        telemetry.setMsTransmissionInterval(50);

        // Loop de inicialização
        while (!isStarted() && !isStopRequested())
        {
            ArrayList<AprilTagDetection> currentDetections = detect.getLatestDetections();

            if(currentDetections.size() != 0)
            {
                boolean tagFound = false;

                for(AprilTagDetection tag : currentDetections)
                {
                    if(tag.id == pos1 || tag.id == pos2 || tag.id == pos3)
                    {
                        tagOfInterest = tag;
                        detectedTagId = tag.id; // Armazena o ID
                        tagFound = true;
                        break;
                    }
                }

                if(tagFound)
                {
                    telemetry.addLine("Tag of interest is in sight!\n\nLocation data:");
                    tagToTelemetry(tagOfInterest);

                }
                else
                {
                    telemetry.addLine("Don't see tag of interest :(");
                    if(tagOfInterest == null) {
                        telemetry.addLine("(The tag has never been seen)");
                    } else {
                        telemetry.addLine("\nBut we HAVE seen the tag before; last seen at:");
                        tagToTelemetry(tagOfInterest);
                    }
                }
            }
            else
            {
                telemetry.addLine("Don't see tag of interest :(");
                if(tagOfInterest == null) {
                    telemetry.addLine("(The tag has never been seen)");
                } else {
                    telemetry.addLine("\nBut we HAVE seen the tag before; last seen at:");
                    tagToTelemetry(tagOfInterest);
                }
            }

            telemetry.update();
            sleep(20);
        }

        waitForStart();

        // CORREÇÃO: Verificar se tagOfInterest não é null antes de acessar
        if(tagOfInterest != null) {
            telemetry.addLine("Tag snapshot:\n");
            tagToTelemetry(tagOfInterest);
            telemetry.update();
        } else {
            telemetry.addLine("No tag snapshot available. Using default: ID " + detectedTagId);
            telemetry.update();
        }

        // CORREÇÃO: Usar detectedTagId em vez de tagOfInterest.id
        if(detectedTagId == pos1){
            telemetry.addLine("Executing action for Tag 21");
            telemetry.update();
            // new InstantCommand(Intake.INSTANCE.take(1));
            telemetry.addLine("Claw opened for Tag 21!");
            telemetry.update();
        }
        else if(detectedTagId == pos2){
            telemetry.addLine("Executing action for Tag 22");
            //   new InstantCommand(Intake.INSTANCE.realese(1));
            telemetry.update();
            // Ações para tag 22
        }
        else if(detectedTagId == pos3){
            telemetry.addLine("Executing action for Tag 23");
            // new InstantCommand(Intake.INSTANCE.stop);
            telemetry.update();
            // Ações para tag 23
        }

        ArrayList<AprilTagDetection> currentDetections = detect.getLatestDetections();
        for(AprilTagDetection tag : currentDetections) {
            switch(tag.id) {
                case 21:
                    new InstantCommand(Intake.INSTANCE.take(1));
                    break;
                case 22:
                    new InstantCommand(Intake.INSTANCE.realese(-1));
                    break;
                case 23:
                    new InstantCommand(Intake.INSTANCE.stop);
                    break;
            }
        }

        // Mantém o programa rodando
        while (opModeIsActive()) {
            sleep(20);
        }
    }

    void tagToTelemetry(AprilTagDetection detection)
    {
        if (detection == null || detection.pose == null || detection.pose.R == null) {
            telemetry.addLine("Invalid detection data");
            return;
        }

        try {
            Orientation rot = Orientation.getOrientation(detection.pose.R, AxesReference.INTRINSIC, AxesOrder.YXZ, AngleUnit.DEGREES);

            telemetry.addLine(String.format("\nDetected tag ID=%d", detection.id));
            telemetry.addLine(String.format("Translation X: %.2f feet", detection.pose.x*FEET_PER_METER));
            telemetry.addLine(String.format("Translation Y: %.2f feet", detection.pose.y*FEET_PER_METER));
            telemetry.addLine(String.format("Translation Z: %.2f feet", detection.pose.z*FEET_PER_METER));
            telemetry.addLine(String.format("Rotation Yaw: %.2f degrees", rot.firstAngle));
            telemetry.addLine(String.format("Rotation Pitch: %.2f degrees", rot.secondAngle));
            telemetry.addLine(String.format("Rotation Roll: %.2f degrees", rot.thirdAngle));
        } catch (Exception e) {
            telemetry.addLine("Error displaying tag data: " + e.getMessage());
        }
    }




}
