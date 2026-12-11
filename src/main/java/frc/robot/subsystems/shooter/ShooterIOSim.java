package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.Celsius;
import static edu.wpi.first.units.Units.RotationsPerSecond;
import static edu.wpi.first.units.Units.Volts;

import edu.wpi.first.units.measure.AngularVelocity;

public class ShooterIOSim implements ShooterIO {
    // Instant-response model: velocity matches the setpoint immediately.
    // This is intentionally simple — it tests the control flow, not the physics.
    private AngularVelocity currentVelocity = RotationsPerSecond.zero();

    // Rough feedforward estimate to produce a plausible voltage in sim: V ≈ kV × RPS
    private static final double kSimVoltsPerRPS = 0.12;

    @Override
    public void updateInputs(ShooterIOInputs inputs) {
        double simVoltage = currentVelocity.in(RotationsPerSecond) * kSimVoltsPerRPS;

        inputs.motor1Connected   = true;
        inputs.motor1Velocity    = currentVelocity;
        inputs.motor1Voltage     = Volts.of(simVoltage);
        inputs.motor1Temperature = Celsius.of(25.0); // simulated ambient temperature

        inputs.motor2Connected   = true;
        inputs.motor2Velocity    = currentVelocity;
        inputs.motor2Voltage     = Volts.of(simVoltage);
        inputs.motor2Temperature = Celsius.of(25.0);
    }

    @Override
    public void setVelocity(AngularVelocity velocity) {
        currentVelocity = velocity;
    }

    @Override
    public void stop() {
        currentVelocity = RotationsPerSecond.zero();
    }
}
