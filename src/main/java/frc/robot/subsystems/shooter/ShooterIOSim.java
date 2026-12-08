package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.*;

import edu.wpi.first.units.measure.AngularVelocity;

/** Simulation IO for the Shooter subsystem. Instantly tracks commanded velocity. */
public class ShooterIOSim implements ShooterIO {

    private AngularVelocity currentVelocity = RotationsPerSecond.zero();

    @Override
    public void updateInputs(ShooterIOInputs inputs) {
        inputs.motor1Connected = true;
        inputs.motor2Connected = true;
        inputs.motor1Velocity  = currentVelocity;
        inputs.motor2Velocity  = currentVelocity;
        // Currents and temperatures remain at zero in simulation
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
