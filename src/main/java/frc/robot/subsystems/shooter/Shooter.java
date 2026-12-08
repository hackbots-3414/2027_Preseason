package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.*;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import frc.robot.subsystems.shooter.ShooterIO.ShooterIOInputs;

/**
 * Shooter subsystem with two Kraken x60 motors.
 * Drive the motors with shoot() and control speed via SmartDashboard.
 */
public class Shooter extends SubsystemBase {

    private final ShooterIO io;
    private final ShooterIOInputs inputs = new ShooterIOInputs();

    public Shooter(ShooterIO io) {
        this.io = io;

        // Publish the tunable shoot speed so it can be adjusted from SmartDashboard
        SmartDashboard.putNumber("Shooter/ShootVelocityRPS",
            ShooterConstants.kShootVelocity.in(RotationsPerSecond));

        // SmartDashboard command buttons for manual testing
        SmartDashboard.putData("Shooter/Shoot", shoot());
        SmartDashboard.putData("Shooter/Stop", stopCommand());

        // Automatically coast motors whenever the robot is disabled
        RobotModeTriggers.disabled().onTrue(
            this.runOnce(io::stop).ignoringDisable(true));
    }

    @Override
    public void periodic() {
        io.updateInputs(inputs);

        // --- Motor 1 telemetry (AdvantageScope reads these from NetworkTables) ---
        SmartDashboard.putBoolean("Shooter/Motor1/Connected",          inputs.motor1Connected);
        SmartDashboard.putNumber("Shooter/Motor1/VelocityRPS",         inputs.motor1Velocity.in(RotationsPerSecond));
        SmartDashboard.putNumber("Shooter/Motor1/SupplyCurrentAmps",   inputs.motor1SupplyCurrent.in(Amps));
        SmartDashboard.putNumber("Shooter/Motor1/StatorCurrentAmps",   inputs.motor1StatorCurrent.in(Amps));
        SmartDashboard.putNumber("Shooter/Motor1/VoltageV",            inputs.motor1Voltage.in(Volts));
        SmartDashboard.putNumber("Shooter/Motor1/TemperatureC",        inputs.motor1Temperature.in(Celsius));

        // --- Motor 2 telemetry ---
        SmartDashboard.putBoolean("Shooter/Motor2/Connected",          inputs.motor2Connected);
        SmartDashboard.putNumber("Shooter/Motor2/VelocityRPS",         inputs.motor2Velocity.in(RotationsPerSecond));
        SmartDashboard.putNumber("Shooter/Motor2/SupplyCurrentAmps",   inputs.motor2SupplyCurrent.in(Amps));
        SmartDashboard.putNumber("Shooter/Motor2/StatorCurrentAmps",   inputs.motor2StatorCurrent.in(Amps));
        SmartDashboard.putNumber("Shooter/Motor2/VoltageV",            inputs.motor2Voltage.in(Volts));
        SmartDashboard.putNumber("Shooter/Motor2/TemperatureC",        inputs.motor2Temperature.in(Celsius));

        // --- Safety monitoring ---
        double batteryVoltage = RobotController.getBatteryVoltage();
        SmartDashboard.putNumber("Shooter/BatteryVoltageV", batteryVoltage);

        if (batteryVoltage < ShooterConstants.kBrownoutVoltageThreshold) {
            DriverStation.reportWarning(String.format(
                "BROWNOUT: Battery at %.2fV (threshold %.1fV)",
                batteryVoltage, ShooterConstants.kBrownoutVoltageThreshold), false);
        }

        double m1Temp = inputs.motor1Temperature.in(Celsius);
        double m2Temp = inputs.motor2Temperature.in(Celsius);

        if (m1Temp > ShooterConstants.kTemperatureWarningThreshold) {
            DriverStation.reportWarning(String.format(
                "THERMAL: Shooter Motor 1 at %.1f°C", m1Temp), false);
        }
        if (m2Temp > ShooterConstants.kTemperatureWarningThreshold) {
            DriverStation.reportWarning(String.format(
                "THERMAL: Shooter Motor 2 at %.1f°C", m2Temp), false);
        }
    }

    /**
     * Spins the shooter at the velocity configured in SmartDashboard.
     * Re-reads the SmartDashboard value every tick, so speed can be tuned live.
     * Motors coast to a stop when the command ends.
     */
    public Command shoot() {
        return this.run(() -> {
            double velocityRPS = SmartDashboard.getNumber(
                "Shooter/ShootVelocityRPS",
                ShooterConstants.kShootVelocity.in(RotationsPerSecond));
            io.setVelocity(RotationsPerSecond.of(velocityRPS));
        }).finallyDo(io::stop).withName("Shoot");
    }

    /** Immediately coasts both motors to a stop. */
    public Command stopCommand() {
        return this.runOnce(io::stop).withName("Stop Shooter");
    }
}
