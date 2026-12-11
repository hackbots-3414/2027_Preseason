package frc.robot.subsystems.shooter;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.controls.CoastOut;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Temperature;
import edu.wpi.first.units.measure.Voltage;

public class ShooterIOHardware implements ShooterIO {
    private final TalonFX motor1;
    private final TalonFX motor2;

    private final StatusSignal<AngularVelocity> motor1VelocitySignal;
    private final StatusSignal<Voltage>         motor1VoltageSignal;
    private final StatusSignal<Temperature>     motor1TempSignal;
    private final StatusSignal<Current>         motor1StatorCurrentSignal;

    private final StatusSignal<AngularVelocity> motor2VelocitySignal;
    private final StatusSignal<Voltage>         motor2VoltageSignal;
    private final StatusSignal<Temperature>     motor2TempSignal;
    private final StatusSignal<Current>         motor2StatorCurrentSignal;

    // Both motors receive the same velocity setpoint; Slot 0 holds the PID/FF gains
    private final VelocityVoltage velocityControl = new VelocityVoltage(0).withSlot(0);
    private final CoastOut coastControl = new CoastOut();

    public ShooterIOHardware() {
        motor1 = new TalonFX(ShooterConstants.kMotor1Id, ShooterConstants.kCANBus);
        motor1.getConfigurator().apply(ShooterConstants.kMotorConfig);

        motor2 = new TalonFX(ShooterConstants.kMotor2Id, ShooterConstants.kCANBus);
        motor2.getConfigurator().apply(ShooterConstants.kMotorConfig);

        motor1VelocitySignal     = motor1.getVelocity();
        motor1VoltageSignal      = motor1.getMotorVoltage();
        motor1TempSignal         = motor1.getDeviceTemp();
        motor1StatorCurrentSignal = motor1.getStatorCurrent();

        motor2VelocitySignal     = motor2.getVelocity();
        motor2VoltageSignal      = motor2.getMotorVoltage();
        motor2TempSignal         = motor2.getDeviceTemp();
        motor2StatorCurrentSignal = motor2.getStatorCurrent();

        // 50 Hz is sufficient for shooter telemetry; reduces CAN bus load vs default 100 Hz
        motor1VelocitySignal.setUpdateFrequency(50);
        motor1VoltageSignal.setUpdateFrequency(50);
        motor1TempSignal.setUpdateFrequency(50);
        motor1StatorCurrentSignal.setUpdateFrequency(50);

        motor2VelocitySignal.setUpdateFrequency(50);
        motor2VoltageSignal.setUpdateFrequency(50);
        motor2TempSignal.setUpdateFrequency(50);
        motor2StatorCurrentSignal.setUpdateFrequency(50);

        // Disable signals we didn't explicitly configure to free up CAN bandwidth
        motor1.optimizeBusUtilization();
        motor2.optimizeBusUtilization();
    }

    @Override
    public void updateInputs(ShooterIOInputs inputs) {
        // Batch-refresh all signals in one CAN round-trip
        BaseStatusSignal.refreshAll(
            motor1VelocitySignal, motor1VoltageSignal, motor1TempSignal, motor1StatorCurrentSignal,
            motor2VelocitySignal, motor2VoltageSignal, motor2TempSignal, motor2StatorCurrentSignal);

        inputs.motor1Connected = BaseStatusSignal.isAllGood(
            motor1VelocitySignal, motor1VoltageSignal, motor1TempSignal, motor1StatorCurrentSignal);
        inputs.motor1Velocity      = motor1VelocitySignal.getValue();
        inputs.motor1Voltage       = motor1VoltageSignal.getValue();
        inputs.motor1Temperature   = motor1TempSignal.getValue();
        inputs.motor1StatorCurrent = motor1StatorCurrentSignal.getValue();

        inputs.motor2Connected = BaseStatusSignal.isAllGood(
            motor2VelocitySignal, motor2VoltageSignal, motor2TempSignal, motor2StatorCurrentSignal);
        inputs.motor2Velocity      = motor2VelocitySignal.getValue();
        inputs.motor2Voltage       = motor2VoltageSignal.getValue();
        inputs.motor2Temperature   = motor2TempSignal.getValue();
        inputs.motor2StatorCurrent = motor2StatorCurrentSignal.getValue();
    }

    @Override
    public void setVelocity(AngularVelocity velocity) {
        // Both motors commanded simultaneously with the same target
        motor1.setControl(velocityControl.withVelocity(velocity));
        motor2.setControl(velocityControl.withVelocity(velocity));
    }

    @Override
    public void stop() {
        motor1.setControl(coastControl);
        motor2.setControl(coastControl);
    }
}
