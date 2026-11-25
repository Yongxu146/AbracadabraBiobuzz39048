package org.firstinspires.ftc.teamcode.teleop;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp
@Configurable
public class MecanumDrive extends LinearOpMode {

    private CRServo servo;
    private Servo blocker1;
    private Servo blocker2;
    public static double outakeVelocity = 1250.0;
    public static boolean outakeOn = false;
    public static boolean manualOutake = false;
    private double directionFlip = 1;
    private boolean blockerOn = false;

    private TelemetryManager panelsTelemetry;

    @Override
    public void runOpMode() throws InterruptedException {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        // Declare our motors
        // Make sure your ID's match your configuration

        servo = hardwareMap.get(CRServo.class, "servo0");
        blocker1 = hardwareMap.get(Servo.class, "blocker1");
        blocker2 = hardwareMap.get(Servo.class, "blocker2");
        DcMotor FL = hardwareMap.dcMotor.get("FL");
        DcMotor BL = hardwareMap.dcMotor.get("BL");
        DcMotor FR = hardwareMap.dcMotor.get("FR");
        DcMotor BR = hardwareMap.dcMotor.get("BR");
        DcMotor intake = hardwareMap.dcMotor.get("intake");
        DcMotorEx outake = hardwareMap.get(DcMotorEx.class, "Outake");
        outake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        //DcMotor servo = hardwareMap.dcMotor.get("servo");

        // Reverse the right side motors. This may be wrong for your setup.
        // If your robot moves backwards when commanded to go forwards,
        // reverse the left side instead.
        // See the note about this earlier on this page. BR reversed
        FR.setDirection(DcMotorSimple.Direction.REVERSE);
        FL.setDirection(DcMotorSimple.Direction.REVERSE); //mec mount it reverse
        BR.setDirection(DcMotorSimple.Direction.REVERSE);
        BL.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);

        waitForStart();

//        if (isStopRequested()) return;

        while (opModeIsActive()) {
            double y = -gamepad1.left_stick_y; // Remember, Y stick value is reversed
            double x = gamepad1.left_stick_x * 1.1; // Counteract imperfect strafing
            double rx = gamepad1.right_stick_x;

            // Denominator is the largest motor power (absolute value) or 1
            // This ensures all the powers maintain the same ratio,
            // but only if at least one is out of the range [-1, 1]
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;
/*
            blocker1.setPosition(1.0);

            blocker2.setPosition(1.0);
            //blocker2.setPosition(180.0);



 */
            blocker1.setDirection(Servo.Direction.REVERSE);
            blocker2.setDirection(Servo.Direction.FORWARD);

            if (gamepad1.a) {
                intake.setPower(1.0);
            } else {
                intake.setPower(0);
            }

            if (gamepad1.bWasPressed()) {
                if (blockerOn) {
                    blockerOn = false;
                } else {
                    blockerOn = true;
                }
            }
            if(blockerOn) {
                blocker1.setPosition(1.0);
                blocker2.setPosition(1.0);
            } else {
                blocker1.setPosition(0.5);
                blocker2.setPosition(0.5);
            }

            if(gamepad1.x) {
                servo.setPower(1.0);
            }
            else {
                servo.setPower(0);
            }


            if(gamepad1.dpad_left) {
                servo.setPower(-1.0);
            }

            if(gamepad1.dpad_down) {
                intake.setPower(-1.0);
            }

            if(gamepad1.leftBumperWasPressed()){
                manualOutake = false;
                if(outakeOn){
                    outakeOn = false;
                }
                else {
                    outakeOn = true;
                }
            }
            if(gamepad1.rightBumperWasPressed()){
                manualOutake = true;
                if(outakeOn){
                    outakeOn = false;
                }
                else {
                    outakeOn = true;
                }
            }


            if(outakeOn) {
                gamepad1.rumble(1); // 1250 shoots from edge into bucket, meant to be configured via panels
                //while (outakeOn) {
                    if (manualOutake){
                        outake.setVelocity(((gamepad1.left_trigger) * 100.0) * 50);
                    }
                    else {
                        outake.setVelocity(outakeVelocity);
                    //}
                }
            }

            else {
                outake.setVelocity(0.0);
            }





            //if(gamepad1.x){frontLeftPower = 1;}
            //else {frontLeftPower = 0;}
            //if(gamepad1.y){frontRightPower = 1;}
            //else {frontRightPower = 0;}
            //if(gamepad1.a){backLeftPower = 1;}
            //else {backLeftPower = 0;}
            //if(gamepad1.b){backRightPower = 1;}
            //else {backRightPower = 0;}

            panelsTelemetry.addData("Blocker 1 direction",  blocker1.getDirection());
            panelsTelemetry.addData("Blocker 2 direction",  blocker2.getDirection());
            panelsTelemetry.update(telemetry);



            FL.setPower(frontLeftPower);
            BL.setPower(backLeftPower);
            FR.setPower(frontRightPower);
            BR.setPower(backRightPower);
        }
    }
}