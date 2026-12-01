package frc.robot.subsystems.elevator;

public class ElevatorIOSim implements ElevatorIO {
    private double m_position = 0.0;
    private double m_reference = 0.0;

    @Override
    public void updateInputs(ElevatorIOInputs inputs) {
        // Simple first-order lag: 10% closer to target each loop (~1 s settle at 50 Hz)
        m_position = 0.9 * m_position + 0.1 * m_reference;

        inputs.leftPositionRotations  = m_position;
        inputs.rightPositionRotations = m_position;
        inputs.positionRotations      = m_position;
        inputs.referenceRotations     = m_reference;
        inputs.leftMotorConnected     = true;
        inputs.rightMotorConnected    = true;
    }

    @Override
    public void setPosition(double positionRotations) {
        m_reference = positionRotations;
    }
}
