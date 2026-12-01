package frc.robot.subsystems.elevator;

public interface ElevatorIO {
    class ElevatorIOInputs {
        public boolean leftMotorConnected = true;
        public boolean rightMotorConnected = true;
        public double leftVoltage = 0.0;
        public double rightVoltage = 0.0;
        public double leftCurrentAmps = 0.0;
        public double rightCurrentAmps = 0.0;
        public double leftTempCelsius = 0.0;
        public double rightTempCelsius = 0.0;
        public double leftVelocityRPS = 0.0;
        public double rightVelocityRPS = 0.0;
        public double leftPositionRotations = 0.0;
        public double rightPositionRotations = 0.0;
        public double positionRotations = 0.0;
        public double referenceRotations = 0.0;
    }

    void updateInputs(ElevatorIOInputs inputs);

    void setPosition(double positionRotations);
}
