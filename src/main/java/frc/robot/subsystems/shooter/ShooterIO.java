package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.Amps;
import static edu.wpi.first.units.Units.Celsius;
import static edu.wpi.first.units.Units.RotationsPerSecond;
import static edu.wpi.first.units.Units.Volts;

import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Temperature;
import edu.wpi.first.units.measure.Voltage;

public interface ShooterIO {
    void updateInputs(ShooterIOInputs inputs);

    /** Command both flywheel motors to the given velocity setpoint. */
    void setVelocity(AngularVelocity velocity);

    /** Cut power to both flywheel motors (coast to stop). */
    void stop();

    class ShooterIOInputs {
        public boolean motor1Connected = false;
        public AngularVelocity motor1Velocity = RotationsPerSecond.zero();
        public Voltage motor1Voltage = Volts.zero();
        public Temperature motor1Temperature = Celsius.zero();
        public Current motor1StatorCurrent = Amps.zero();

        public boolean motor2Connected = false;
        public AngularVelocity motor2Velocity = RotationsPerSecond.zero();
        public Voltage motor2Voltage = Volts.zero();
        public Temperature motor2Temperature = Celsius.zero();
        public Current motor2StatorCurrent = Amps.zero();
    }
}
