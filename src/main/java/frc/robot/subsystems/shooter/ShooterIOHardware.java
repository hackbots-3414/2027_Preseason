package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.*;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.controls.CoastOut;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.VelocityDutyCycle;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import edu.wpi.first.units.measure.AngularVelocity;

/** Real-hardware IO for the Shooter subsystem using two Kraken x60 (TalonFX) motors. */
public class ShooterIOHardware implements ShooterIO {

    private final TalonFX motor1; // Leader motor
    private final TalonFX motor2; // Follower motor

    private final VelocityDutyCycle velocityControl = new VelocityDutyCycle(0);
    private final CoastOut coastControl = new CoastOut();

    public ShooterIOHardware() {
        motor1 = new TalonFX(ShooterConstants.kMotor1Id);
        motor1.getConfigurator().apply(ShooterConstants.kMotorConfig);

        motor2 = new TalonFX(ShooterConstants.kMotor2Id);
        motor2.getConfigurator().apply(ShooterConstants.kMotorConfig);
        // Motor 2 mirrors motor 1; alignment controls spin direction for the physical mounting
        motor2.setControl(new Follower(ShooterConstants.kMotor1Id, ShooterConstants.kMotor2Alignment));
    }

    @Override
    public void updateInputs(ShooterIOInputs inputs) {
        // Check connectivity and read motor 1 signals
        inputs.motor1Connected = BaseStatusSignal.isAllGood(
            motor1.getVelocity(false),
            motor1.getMotorVoltage(false),
            motor1.getDeviceTemp(false));
        inputs.motor1Velocity      = motor1.getVelocity(false).getValue();
        inputs.motor1SupplyCurrent = motor1.getSupplyCurrent(false).getValue();
        inputs.motor1StatorCurrent = motor1.getStatorCurrent(false).getValue();
        inputs.motor1Voltage       = motor1.getMotorVoltage(false).getValue();
        inputs.motor1Temperature   = motor1.getDeviceTemp(false).getValue();

        // Check connectivity and read motor 2 signals
        inputs.motor2Connected = BaseStatusSignal.isAllGood(
            motor2.getVelocity(false),
            motor2.getMotorVoltage(false),
            motor2.getDeviceTemp(false));
        inputs.motor2Velocity      = motor2.getVelocity(false).getValue();
        inputs.motor2SupplyCurrent = motor2.getSupplyCurrent(false).getValue();
        inputs.motor2StatorCurrent = motor2.getStatorCurrent(false).getValue();
        inputs.motor2Voltage       = motor2.getMotorVoltage(false).getValue();
        inputs.motor2Temperature   = motor2.getDeviceTemp(false).getValue();
    }

    @Override
    public void setVelocity(AngularVelocity velocity) {
        // Motor 2 follows automatically; only motor 1 needs the control request
        motor1.setControl(velocityControl.withVelocity(velocity));
    }

    @Override
    public void stop() {
        motor1.setControl(coastControl);
    }
}
