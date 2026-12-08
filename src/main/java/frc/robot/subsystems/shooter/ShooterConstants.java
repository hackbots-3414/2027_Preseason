package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.*;

import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.units.measure.AngularVelocity;

/** Tunable constants for the Shooter subsystem. */
public final class ShooterConstants {

    // CAN IDs for the two Kraken x60 (TalonFX) shooter motors
    public static final int kMotor1Id = 50;
    public static final int kMotor2Id = 51;

    /**
     * Alignment of motor 2 relative to motor 1.
     * Use Opposed for two motors mounted facing each other (back-to-back),
     * or Aligned if both motors spin in the same physical direction.
     */
    public static final MotorAlignmentValue kMotor2Alignment = MotorAlignmentValue.Opposed;

    // Target velocity while shooting — primary tuning value
    public static final AngularVelocity kShootVelocity = RotationsPerSecond.of(80.0);

    // Battery voltage below which a brownout warning is logged
    public static final double kBrownoutVoltageThreshold = 7.0; // Volts

    // Motor temperature above which a thermal warning is logged
    public static final double kTemperatureWarningThreshold = 60.0; // Celsius

    // Current limits — protects motors and wiring
    public static final double kSupplyCurrentLimit = 60.0;  // Amps
    public static final double kStatorCurrentLimit = 80.0;  // Amps

    // Velocity PID gains for VelocityDutyCycle control. Tune on the robot.
    public static final double kP = 0.1;
    public static final double kI = 0.0;
    public static final double kD = 0.0;
    public static final double kS = 0.05;   // Static friction, duty-cycle units
    public static final double kV = 0.009;  // ~1/max RPS feedforward, duty-cycle units

    /** Shared motor configuration applied to both shooter motors. */
    public static final TalonFXConfiguration kMotorConfig = new TalonFXConfiguration()
        .withSlot0(new Slot0Configs()
            .withKP(kP)
            .withKI(kI)
            .withKD(kD)
            .withKS(kS)
            .withKV(kV))
        .withMotorOutput(new MotorOutputConfigs()
            .withNeutralMode(NeutralModeValue.Coast)
            .withInverted(InvertedValue.CounterClockwise_Positive))
        .withCurrentLimits(new CurrentLimitsConfigs()
            .withSupplyCurrentLimitEnable(true)
            .withStatorCurrentLimitEnable(true)
            .withSupplyCurrentLimit(kSupplyCurrentLimit)
            .withStatorCurrentLimit(kStatorCurrentLimit));
}
