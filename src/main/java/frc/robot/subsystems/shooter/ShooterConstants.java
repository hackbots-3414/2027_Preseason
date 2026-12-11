package frc.robot.subsystems.shooter;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

public final class ShooterConstants {
    public static final int kMotor1Id = 53;
    public static final int kMotor2Id = 54;
    public static final CANBus kCANBus = new CANBus("CANivore");

    // SmartDashboard key the driver edits to change target velocity; set once at boot
    public static final String kTargetVelocityKey = "Shooter/Target Velocity (RPS)";
    public static final double kDefaultTargetVelocityRPS = 20.0;

    // Battery safety threshold — log a warning if voltage drops below this
    public static final double kBrownoutThresholdVolts = 7.0;
    // Motor overtemperature threshold — log a warning if either motor exceeds this
    public static final double kMotorTempWarningCelsius = 70.0;

    /**
     * VelocityVoltage gains for Slot 0.
     * kV is estimated from Kraken X60 free speed (~100 RPS at 12 V) → kV = 12/100 = 0.12 V/RPS.
     * kP and kS need field tuning; start with kP = 0 for a pure-feedforward first spin.
     */
    public static final TalonFXConfiguration kMotorConfig = new TalonFXConfiguration()
        .withSlot0(new Slot0Configs()
            .withKS(0.3)   // volts to overcome static friction
            .withKV(0.12)  // volts per RPS (feedforward)
            .withKP(0.5))  // volts per RPS of error (tune on robot)
        .withMotorOutput(new MotorOutputConfigs()
            .withNeutralMode(NeutralModeValue.Coast)
            .withInverted(InvertedValue.CounterClockwise_Positive))
        .withCurrentLimits(new CurrentLimitsConfigs()
            .withSupplyCurrentLimitEnable(true)
            .withStatorCurrentLimitEnable(true)
            .withSupplyCurrentLimit(60)
            .withStatorCurrentLimit(100));
}
