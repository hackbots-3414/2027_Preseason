package frc.robot.subsystems.elevator;

import edu.wpi.first.util.datalog.BooleanLogEntry;
import edu.wpi.first.util.datalog.DataLog;
import edu.wpi.first.util.datalog.DoubleLogEntry;
import edu.wpi.first.util.datalog.StringLogEntry;
import edu.wpi.first.wpilibj.DataLogManager;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.Mechanism2d;
import edu.wpi.first.wpilibj.smartdashboard.MechanismLigament2d;
import edu.wpi.first.wpilibj.smartdashboard.MechanismRoot2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.subsystems.elevator.ElevatorIO.ElevatorIOInputs;

public class Elevator extends SubsystemBase {
    private final ElevatorIO m_io;
    private final ElevatorIOInputs m_inputs = new ElevatorIOInputs();
    private String m_currentLevel = "None";
    private int m_tempWarnCycle = 0;

    // AdvantageScope DataLog entries — open the .wpilog file in AdvantageScope after a run
    private final DoubleLogEntry m_logLeftVoltage;
    private final DoubleLogEntry m_logRightVoltage;
    private final DoubleLogEntry m_logLeftCurrent;
    private final DoubleLogEntry m_logRightCurrent;
    private final DoubleLogEntry m_logLeftTemp;
    private final DoubleLogEntry m_logRightTemp;
    private final DoubleLogEntry m_logLeftVelocity;
    private final DoubleLogEntry m_logRightVelocity;
    private final DoubleLogEntry m_logLeftPosition;
    private final DoubleLogEntry m_logRightPosition;
    private final DoubleLogEntry m_logPosition;
    private final DoubleLogEntry m_logReference;
    private final BooleanLogEntry m_logLeftConnected;
    private final BooleanLogEntry m_logRightConnected;
    private final StringLogEntry m_logLevel;
    private final BooleanLogEntry m_logAtTarget;

    // Mechanism2d shows the elevator's physical height; visible in Glass / Elastic
    private final Mechanism2d m_mechanism;
    private final MechanismLigament2d m_elevatorLigament;

    public Elevator() {
        m_io = Robot.isReal() ? new ElevatorIOHardware() : new ElevatorIOSim();

        DataLog log = DataLogManager.getLog();
        m_logLeftVoltage    = new DoubleLogEntry(log, "Elevator/Left Voltage (V)");
        m_logRightVoltage   = new DoubleLogEntry(log, "Elevator/Right Voltage (V)");
        m_logLeftCurrent    = new DoubleLogEntry(log, "Elevator/Left Current (A)");
        m_logRightCurrent   = new DoubleLogEntry(log, "Elevator/Right Current (A)");
        m_logLeftTemp       = new DoubleLogEntry(log, "Elevator/Left Temp (C)");
        m_logRightTemp      = new DoubleLogEntry(log, "Elevator/Right Temp (C)");
        m_logLeftVelocity   = new DoubleLogEntry(log, "Elevator/Left Velocity (RPS)");
        m_logRightVelocity  = new DoubleLogEntry(log, "Elevator/Right Velocity (RPS)");
        m_logLeftPosition   = new DoubleLogEntry(log, "Elevator/Left Position (rot)");
        m_logRightPosition  = new DoubleLogEntry(log, "Elevator/Right Position (rot)");
        m_logPosition       = new DoubleLogEntry(log, "Elevator/Position (rot)");
        m_logReference      = new DoubleLogEntry(log, "Elevator/Reference (rot)");
        m_logLeftConnected  = new BooleanLogEntry(log, "Elevator/Left Motor Connected");
        m_logRightConnected = new BooleanLogEntry(log, "Elevator/Right Motor Connected");
        m_logLevel          = new StringLogEntry(log, "Elevator/Current Level");
        m_logAtTarget       = new BooleanLogEntry(log, "Elevator/At Target");

        // Canvas height matches the elevator's maximum travel in meters
        double canvasHeightMeters = ElevatorConstants.kForwardSoftLimit / ElevatorConstants.kMetersToRotations;
        m_mechanism = new Mechanism2d(0.5, canvasHeightMeters + 0.1);
        MechanismRoot2d root = m_mechanism.getRoot("Elevator Root", 0.25, 0);
        m_elevatorLigament = root.append(new MechanismLigament2d("Elevator", 0, 90));
        SmartDashboard.putData("Elevator/Mechanism", m_mechanism);

        // Buttons on SmartDashboard for quick testing without a physical controller
        SmartDashboard.putData("Elevator/Go L1", goToL1());
        SmartDashboard.putData("Elevator/Go L2", goToL2());
        SmartDashboard.putData("Elevator/Go L3", goToL3());
        SmartDashboard.putData("Elevator/Go L4", goToL4());
    }

    @Override
    public void periodic() {
        m_io.updateInputs(m_inputs);
        logToDataLog();
        checkMotorTemperature();
        updateDashboard();
    }

    private void logToDataLog() {
        m_logLeftVoltage.append(m_inputs.leftVoltage);
        m_logRightVoltage.append(m_inputs.rightVoltage);
        m_logLeftCurrent.append(m_inputs.leftCurrentAmps);
        m_logRightCurrent.append(m_inputs.rightCurrentAmps);
        m_logLeftTemp.append(m_inputs.leftTempCelsius);
        m_logRightTemp.append(m_inputs.rightTempCelsius);
        m_logLeftVelocity.append(m_inputs.leftVelocityRPS);
        m_logRightVelocity.append(m_inputs.rightVelocityRPS);
        m_logLeftPosition.append(m_inputs.leftPositionRotations);
        m_logRightPosition.append(m_inputs.rightPositionRotations);
        m_logPosition.append(m_inputs.positionRotations);
        m_logReference.append(m_inputs.referenceRotations);
        m_logLeftConnected.append(m_inputs.leftMotorConnected);
        m_logRightConnected.append(m_inputs.rightMotorConnected);
        m_logLevel.append(m_currentLevel);
        m_logAtTarget.append(isAtTarget());
    }

    private void checkMotorTemperature() {
        boolean leftHot  = m_inputs.leftTempCelsius  > ElevatorConstants.kMotorTempWarnCelsius;
        boolean rightHot = m_inputs.rightTempCelsius > ElevatorConstants.kMotorTempWarnCelsius;
        if (leftHot || rightHot) {
            // Rate-limit to roughly once every 5 seconds (250 cycles at 50 Hz)
            if (m_tempWarnCycle++ % 250 == 0) {
                if (leftHot) {
                    DataLogManager.log("ELEVATOR TEMP WARNING: Left motor " + m_inputs.leftTempCelsius + " C");
                    DriverStation.reportWarning("Elevator left motor overheating: " + m_inputs.leftTempCelsius + " C", false);
                }
                if (rightHot) {
                    DataLogManager.log("ELEVATOR TEMP WARNING: Right motor " + m_inputs.rightTempCelsius + " C");
                    DriverStation.reportWarning("Elevator right motor overheating: " + m_inputs.rightTempCelsius + " C", false);
                }
            }
        } else {
            m_tempWarnCycle = 0; // reset so the next overheat logs immediately
        }
    }

    private void updateDashboard() {
        // Convert drum rotations to meters for the Mechanism2d visual
        double positionMeters = m_inputs.positionRotations / ElevatorConstants.kMetersToRotations;
        m_elevatorLigament.setLength(positionMeters);

        SmartDashboard.putNumber("Elevator/Position (rot)", m_inputs.positionRotations);
        SmartDashboard.putNumber("Elevator/Reference (rot)", m_inputs.referenceRotations);
        SmartDashboard.putString("Elevator/Current Level", m_currentLevel);
        SmartDashboard.putBoolean("Elevator/At Target", isAtTarget());
        SmartDashboard.putBoolean("Elevator/Left Motor OK", m_inputs.leftMotorConnected);
        SmartDashboard.putBoolean("Elevator/Right Motor OK", m_inputs.rightMotorConnected);
    }

    public boolean isAtTarget() {
        return Math.abs(m_inputs.positionRotations - m_inputs.referenceRotations) < ElevatorConstants.kTolerance;
    }

    private Command goTo(double positionRotations, String levelName) {
        return runOnce(() -> {
            m_io.setPosition(positionRotations);
            m_currentLevel = levelName;
        }).withName("Elevator -> " + levelName);
    }

    public Command goToL1() { return goTo(ElevatorConstants.kL1Height, "L1"); }
    public Command goToL2() { return goTo(ElevatorConstants.kL2Height, "L2"); }
    public Command goToL3() { return goTo(ElevatorConstants.kL3Height, "L3"); }
    public Command goToL4() { return goTo(ElevatorConstants.kL4Height, "L4"); }
}
