package frc.robot.subsystems.elevator;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Temperature;
import edu.wpi.first.units.measure.Voltage;

public class ElevatorIOHardware implements ElevatorIO {
    private final TalonFX m_rightMotor;
    private final TalonFX m_leftMotor;

    // MotionMagicVoltage sends a position target; Phoenix 6 profiles the motion automatically
    private final MotionMagicVoltage m_control = new MotionMagicVoltage(0).withSlot(0);
    private double m_reference = 0.0;

    private final StatusSignal<Voltage> m_leftVoltage;
    private final StatusSignal<Voltage> m_rightVoltage;
    private final StatusSignal<Current> m_leftCurrent;
    private final StatusSignal<Current> m_rightCurrent;
    private final StatusSignal<Temperature> m_leftTemp;
    private final StatusSignal<Temperature> m_rightTemp;
    private final StatusSignal<AngularVelocity> m_leftVelocity;
    private final StatusSignal<AngularVelocity> m_rightVelocity;
    private final StatusSignal<Angle> m_leftPosition;
    private final StatusSignal<Angle> m_rightPosition;

    public ElevatorIOHardware() {
        m_rightMotor = new TalonFX(ElevatorConstants.kRightMotorID);
        m_leftMotor = new TalonFX(ElevatorConstants.kLeftMotorID);

        m_rightMotor.getConfigurator().apply(ElevatorConstants.kMotorConfig);
        m_leftMotor.getConfigurator().apply(ElevatorConstants.kMotorConfig);

        // Left follows right; Opposed because the motors face each other on the elevator
        m_leftMotor.setControl(new Follower(ElevatorConstants.kRightMotorID,
            ElevatorConstants.kInvertLeft ? MotorAlignmentValue.Opposed : MotorAlignmentValue.Aligned));

        // Zero encoders on startup; a full auto-zero routine can be added later
        m_rightMotor.setPosition(0.0);
        m_leftMotor.setPosition(0.0);

        m_leftVoltage  = m_leftMotor.getMotorVoltage();
        m_rightVoltage = m_rightMotor.getMotorVoltage();
        m_leftCurrent  = m_leftMotor.getSupplyCurrent();
        m_rightCurrent = m_rightMotor.getSupplyCurrent();
        m_leftTemp     = m_leftMotor.getDeviceTemp();
        m_rightTemp    = m_rightMotor.getDeviceTemp();
        m_leftVelocity  = m_leftMotor.getVelocity();
        m_rightVelocity = m_rightMotor.getVelocity();
        m_leftPosition  = m_leftMotor.getPosition();
        m_rightPosition = m_rightMotor.getPosition();

        // 50 Hz matches the robot loop rate so every periodic() gets fresh data
        BaseStatusSignal.setUpdateFrequencyForAll(50.0,
            m_leftVoltage,  m_rightVoltage,
            m_leftCurrent,  m_rightCurrent,
            m_leftTemp,     m_rightTemp,
            m_leftVelocity, m_rightVelocity,
            m_leftPosition, m_rightPosition);
    }

    @Override
    public void updateInputs(ElevatorIOInputs inputs) {
        BaseStatusSignal.refreshAll(
            m_leftVoltage,  m_rightVoltage,
            m_leftCurrent,  m_rightCurrent,
            m_leftTemp,     m_rightTemp,
            m_leftVelocity, m_rightVelocity,
            m_leftPosition, m_rightPosition);

        inputs.leftMotorConnected = BaseStatusSignal.isAllGood(
            m_leftVoltage, m_leftCurrent, m_leftTemp, m_leftVelocity, m_leftPosition);
        inputs.rightMotorConnected = BaseStatusSignal.isAllGood(
            m_rightVoltage, m_rightCurrent, m_rightTemp, m_rightVelocity, m_rightPosition);

        inputs.leftVoltage          = m_leftVoltage.getValueAsDouble();
        inputs.rightVoltage         = m_rightVoltage.getValueAsDouble();
        inputs.leftCurrentAmps      = m_leftCurrent.getValueAsDouble();
        inputs.rightCurrentAmps     = m_rightCurrent.getValueAsDouble();
        inputs.leftTempCelsius      = m_leftTemp.getValueAsDouble();
        inputs.rightTempCelsius     = m_rightTemp.getValueAsDouble();
        inputs.leftVelocityRPS      = m_leftVelocity.getValueAsDouble();
        inputs.rightVelocityRPS     = m_rightVelocity.getValueAsDouble();
        inputs.leftPositionRotations  = m_leftPosition.getValueAsDouble();
        inputs.rightPositionRotations = m_rightPosition.getValueAsDouble();
        inputs.positionRotations    = inputs.rightPositionRotations;
        inputs.referenceRotations   = m_reference;
    }

    @Override
    public void setPosition(double positionRotations) {
        m_rightMotor.setControl(m_control.withPosition(positionRotations));
        m_reference = positionRotations;
    }
}
