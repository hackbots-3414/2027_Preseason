package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.Celsius;
import static edu.wpi.first.units.Units.RotationsPerSecond;
import static edu.wpi.first.units.Units.Volts;

import edu.wpi.first.wpilibj.DataLogManager;
import edu.wpi.first.wpilibj.RobotBase;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;

import frc.robot.subsystems.shooter.ShooterIO.ShooterIOInputs;

public class Shooter extends SubsystemBase {
    private final ShooterIO io;
    private final ShooterIOInputs inputs = new ShooterIOInputs();

    // Tracks what velocity was commanded this tick (0 when idle) for dashboard display
    private double activeTargetRPS = 0.0;
    private boolean isShooting = false;

    public Shooter() {
        io = RobotBase.isReal() ? new ShooterIOHardware() : new ShooterIOSim();

        // Set the tunable target velocity ONCE so the driver can then adjust it in SmartDashboard.
        // Never call putNumber for this key again — only use getNumber so the driver's edits persist.
        SmartDashboard.putNumber(ShooterConstants.kTargetVelocityKey,
            ShooterConstants.kDefaultTargetVelocityRPS);

        // Guarantee both motors are off whenever the robot is disabled or disconnected
        RobotModeTriggers.disabled().onTrue(
            this.runOnce(io::stop).ignoringDisable(true));
    }

    @Override
    public void periodic() {
        io.updateInputs(inputs);

        // ── Telemetry (SmartDashboard entries are auto-logged to .wpilog by DataLogManager) ──
        // Open in AdvantageScope under /NT/SmartDashboard/Shooter/...
        SmartDashboard.putNumber("Shooter/Active Target (RPS)", activeTargetRPS);
        SmartDashboard.putNumber("Shooter/Motor1 Velocity (RPS)",
            inputs.motor1Velocity.in(RotationsPerSecond));
        SmartDashboard.putNumber("Shooter/Motor2 Velocity (RPS)",
            inputs.motor2Velocity.in(RotationsPerSecond));
        SmartDashboard.putNumber("Shooter/Motor1 Voltage (V)",
            inputs.motor1Voltage.in(Volts));
        SmartDashboard.putNumber("Shooter/Motor2 Voltage (V)",
            inputs.motor2Voltage.in(Volts));

        // State indicators for Elastic / Glass in simulation
        SmartDashboard.putBoolean("Shooter/Is Shooting", isShooting);
        SmartDashboard.putString("Shooter/State", isShooting ? "SHOOTING" : "IDLE");
        SmartDashboard.putBoolean("Shooter/Motor1 Connected", inputs.motor1Connected);
        SmartDashboard.putBoolean("Shooter/Motor2 Connected", inputs.motor2Connected);

        // ── Battery brownout check ──
        double batteryVolts = RobotController.getBatteryVoltage();
        SmartDashboard.putNumber("Shooter/Battery Voltage (V)", batteryVolts);
        if (batteryVolts < ShooterConstants.kBrownoutThresholdVolts) {
            DataLogManager.log(String.format(
                "[SHOOTER WARNING] Battery %.2f V is below brownout threshold (%.1f V)",
                batteryVolts, ShooterConstants.kBrownoutThresholdVolts));
        }

        // ── Motor overtemperature check ──
        warnIfOvertemp("Motor1", inputs.motor1Temperature.in(Celsius));
        warnIfOvertemp("Motor2", inputs.motor2Temperature.in(Celsius));
    }

    private void warnIfOvertemp(String label, double tempC) {
        if (tempC > ShooterConstants.kMotorTempWarningCelsius) {
            DataLogManager.log(String.format(
                "[SHOOTER WARNING] Shooter %s overheating: %.1f °C (threshold %.1f °C)",
                label, tempC, ShooterConstants.kMotorTempWarningCelsius));
        }
    }

    /**
     * L2: start shooting at the velocity set in SmartDashboard.
     * Keeps running until L1 (stopCommand) is pressed or the robot is disabled.
     */
    public Command shootCommand() {
        return this.run(() -> {
            // Re-read every tick so a mid-match dashboard edit takes effect immediately
            activeTargetRPS = SmartDashboard.getNumber(
                ShooterConstants.kTargetVelocityKey,
                ShooterConstants.kDefaultTargetVelocityRPS);
            io.setVelocity(RotationsPerSecond.of(activeTargetRPS));
            isShooting = true;
        })
        .finallyDo(() -> {
            io.stop();
            isShooting = false;
            activeTargetRPS = 0.0;
        })
        .withName("Shoot");
    }

    /**
     * L1: stop shooting immediately. Cancels shootCommand by requiring the same subsystem.
     */
    public Command stopCommand() {
        return this.runOnce(() -> {
            io.stop();
            isShooting = false;
            activeTargetRPS = 0.0;
        })
        .withName("StopShooter");
    }
}
