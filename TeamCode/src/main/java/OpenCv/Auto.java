package OpenCv;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.openftc.apriltag.AprilTagDetection;
import org.openftc.easyopencv.OpenCvCamera;
import org.openftc.easyopencv.OpenCvCameraFactory;
import org.openftc.easyopencv.OpenCvCameraRotation;
import org.openftc.easyopencv.OpenCvWebcam;
import java.util.ArrayList;
import OpenCv.detect;
import Subsystems.Intake;
import dev.nextftc.core.commands.utility.InstantCommand;
import dev.nextftc.core.components.BindingsComponent;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.extensions.pedro.PedroComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

@Autonomous(name = "aut")
public class Auto extends NextFTCOpMode {

    public Auto(){
        addComponents(
                new SubsystemComponent(Intake.INSTANCE  ),
                BulkReadComponent.INSTANCE,
                BindingsComponent.INSTANCE,
                new PedroComponent(Constants::createFollower)
        );
    }

    private OpenCvCamera camera;
    private detect detect;
    private AprilTagDetection tagOfInterest = null;
    private int detectedTagId = 21;
    private boolean cameraInitialized = false;

    // Constantes
    final int pos1 = 21;
    final int pos2 = 22;
    final int pos3 = 23;

    @Override
    public void onInit() {
        telemetry.addData("Status", "Iniciando câmera...");
        telemetry.update();

        try {
            int cameraMonitorViewId = hardwareMap.appContext.getResources().getIdentifier("cameraMonitorViewId", "id", hardwareMap.appContext.getPackageName());
            camera = OpenCvCameraFactory.getInstance().createWebcam(hardwareMap.get(WebcamName.class, "Webcam 1"), cameraMonitorViewId);
            detect = new detect(0.166, 578.272, 578.272, 402.145, 221.506);

            camera.setPipeline(detect);
            camera.openCameraDeviceAsync(new OpenCvCamera.AsyncCameraOpenListener() {
                @Override
                public void onOpened() {
                    try {
                        camera.startStreaming(800, 448, OpenCvCameraRotation.UPRIGHT);
                        cameraInitialized = true;
                        telemetry.addData("Câmera", "Inicializada");
                    } catch (Exception e) {
                        telemetry.addData("Erro Streaming", e.getMessage());
                    }
                }

                @Override
                public void onError(int errorCode) {
                    telemetry.addData("Erro Câmera", errorCode);
                }
            });
        } catch (Exception e) {
            telemetry.addData("Erro Init", e.getMessage());
        }
    }

    @Override
    public void onWaitForStart() {
        if (!cameraInitialized) {
            telemetry.addData("Status", "Aguardando câmera...");
            telemetry.update();
            return;
        }

        try {
            ArrayList<AprilTagDetection> currentDetections = detect.getLatestDetections();

            if(currentDetections != null && !currentDetections.isEmpty()) {
                for(AprilTagDetection tag : currentDetections) {
                    if(tag.id == pos1 || tag.id == pos2 || tag.id == pos3) {
                        tagOfInterest = tag;
                        detectedTagId = tag.id;
                        break;
                    }
                }
            }

            telemetry.addData("Tag Detectada", detectedTagId);
            telemetry.addData("Status", "Aguardando START...");
        } catch (Exception e) {
            telemetry.addData("Erro Detecção", e.getMessage());
        }

        telemetry.update();
    }

    @Override
    public void onStartButtonPressed() {
        telemetry.addData("Status", "Start pressionado - Tag: " + detectedTagId);
        telemetry.update();

        try {
            switch(detectedTagId) {
                case pos1:
                    new InstantCommand(Intake.INSTANCE.take(1)).schedule();
                    break;
                case pos2:
                    new InstantCommand(Intake.INSTANCE.realese(-1)).schedule();
                    break;
                case pos3:
                    new InstantCommand(Intake.INSTANCE.stop).schedule();
                    break;
            }
        } catch (Exception e) {
            telemetry.addData("Erro Start", e.getMessage());
        }
    }

    @Override
    public void onUpdate() {
        if (!opModeIsActive()) {
            return;
        }

        // Sua lógica principal de movimento com PedroPathing aqui
        telemetry.addData("Status", "Executando - Tag: " + detectedTagId);
        telemetry.update();
    }

    @Override
    public void onStop() {
        if (camera != null) {
            try {
                camera.stopStreaming();
                camera.closeCameraDevice();
            } catch (Exception e) {
                // Ignora erros no stop
            }
        }
        telemetry.addData("Status", "Parado");
        telemetry.update();
    }
}