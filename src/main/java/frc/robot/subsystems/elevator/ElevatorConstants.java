package frc.robot.subsystems.elevator;

import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.configs.FeedbackConfigs;
import com.ctre.phoenix6.configs.MotionMagicConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.SoftwareLimitSwitchConfigs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.math.util.Units;

public final class ElevatorConstants {
    // CAN IDs — matches 2025_Reefscape hardware layout
    static final int kLeftMotorID = 51;
    static final int kRightMotorID = 52;

    // "" = default roboRIO CAN bus. Change to "CANivore" if the motors are on a CANivore.
    static final String kCANBus = "";

    // Left motor is physically mirrored — follower applies opposite direction
    static final boolean kInvertLeft = true;

    static final double kSupplyCurrentLimitAmps = 100.0;

    // Gear ratio: motor rotor → drum output shaft
    private static final double kRotorToSensorRatio = 5.2;
    private static final double kSensorToMechanismRatio = 1.0;
    static final double kGearRatio = kRotorToSensorRatio * kSensorToMechanismRatio;

    private static final double kDrumRadiusMeters = Units.inchesToMeters(2.256 / 2.0);

    // Converts meters of carriage travel to drum rotations (used for position units)
    static final double kMetersToRotations = 1.0 / (kDrumRadiusMeters * 2.0 * Math.PI);

    // One inch expressed in drum rotations — mirrors ElevatorConstants.kInch from 2025 repo
    static final double kInchInRotations = Units.inchesToMeters(1.0) * kMetersToRotations;

    // Target heights (drum rotations) — taken directly from 2025_Reefscape ElevatorState.java
    static final double kL1Height = 2.63;
    static final double kL2Height = 4.016 + 4.0 * kInchInRotations;
    static final double kL3Height = 7.257 - 4.0 * kInchInRotations;
    static final double kL4Height = 9.757 + 0.3 * kInchInRotations;

    // Travel limits (drum rotations)
    static final double kForwardSoftLimit = 11.15;
    static final double kReverseSoftLimit = 0.0;

    // "Close enough" to consider the elevator at its target
    static final double kTolerance = 0.06;

    // Motion Magic profile limits
    static final double kMaxSpeed = 32.0;
    static final double kMaxAcceleration = 48.0;
    static final double kMaxJerk = 480.0;

    // Log a warning when either motor exceeds this temperature
    static final double kMotorTempWarnCelsius = 60.0;

    // Shared TalonFX configuration applied to both motors
    static final TalonFXConfiguration kMotorConfig = new TalonFXConfiguration()
        .withMotorOutput(new MotorOutputConfigs()
            .withNeutralMode(NeutralModeValue.Brake)
            .withInverted(InvertedValue.CounterClockwise_Positive))
        .withFeedback(new FeedbackConfigs()
            .withFeedbackSensorSource(FeedbackSensorSourceValue.RotorSensor)
            .withSensorToMechanismRatio(kGearRatio))
        .withCurrentLimits(new CurrentLimitsConfigs()
            .withSupplyCurrentLimitEnable(true)
            .withSupplyCurrentLimit(kSupplyCurrentLimitAmps))
        .withSoftwareLimitSwitch(new SoftwareLimitSwitchConfigs()
            .withForwardSoftLimitThreshold(kForwardSoftLimit)
            .withForwardSoftLimitEnable(true)
            .withReverseSoftLimitThreshold(kReverseSoftLimit)
            .withReverseSoftLimitEnable(true))
        .withSlot0(new Slot0Configs()
            .withGravityType(GravityTypeValue.Elevator_Static)
            .withKP(20.0)
            .withKI(0.0)
            .withKD(0.0)
            .withKS(0.125)
            .withKV(3.59 * (kDrumRadiusMeters * 2.0 * Math.PI))
            .withKA(0.05 * (kDrumRadiusMeters * 2.0 * Math.PI))
            .withKG(0.42))
        .withMotionMagic(new MotionMagicConfigs()
            .withMotionMagicCruiseVelocity(kMaxSpeed)
            .withMotionMagicAcceleration(kMaxAcceleration)
            .withMotionMagicJerk(kMaxJerk));
}
