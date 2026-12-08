package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.*;

import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Temperature;
import edu.wpi.first.units.measure.Voltage;

/** IO interface for the Shooter subsystem. Implemented by hardware and sim classes. */
public interface ShooterIO {

    /** Set both motors to the given velocity. */
    void setVelocity(AngularVelocity velocity);

    /** Coast both motors to a stop. */
    void stop();

    /** Populate inputs with the latest sensor readings. Called every periodic tick. */
    void updateInputs(ShooterIOInputs inputs);

    /** Sensor readings from both shooter motors, logged each periodic tick. */
    class ShooterIOInputs {
        // Motor 1 (leader)
        public boolean motor1Connected = false;
        public AngularVelocity motor1Velocity     = RotationsPerSecond.zero();
        public Current        motor1SupplyCurrent = Amps.zero();
        public Current        motor1StatorCurrent = Amps.zero();
        public Voltage        motor1Voltage       = Volts.zero();
        public Temperature    motor1Temperature   = Celsius.zero();

        // Motor 2 (follower)
        public boolean motor2Connected = false;
        public AngularVelocity motor2Velocity     = RotationsPerSecond.zero();
        public Current        motor2SupplyCurrent = Amps.zero();
        public Current        motor2StatorCurrent = Amps.zero();
        public Voltage        motor2Voltage       = Volts.zero();
        public Temperature    motor2Temperature   = Celsius.zero();
    }
}
