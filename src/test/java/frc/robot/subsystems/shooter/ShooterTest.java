package frc.robot.subsystems.shooter;

import static edu.wpi.first.units.Units.*;
import static org.junit.jupiter.api.Assertions.*;

import edu.wpi.first.hal.HAL;
import edu.wpi.first.wpilibj.simulation.DriverStationSim;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import org.junit.jupiter.api.*;

class ShooterTest {

    @BeforeAll
    static void setupHAL() {
        // Required to use any WPILib class (SubsystemBase, CommandScheduler, etc.)
        assert HAL.initialize(500, 0) : "HAL failed to initialize";
    }

    @BeforeEach
    void enableRobot() {
        // Enable the robot so commands are not auto-cancelled by disabled-mode checks
        DriverStationSim.setEnabled(true);
        DriverStationSim.notifyNewData();
        CommandScheduler.getInstance().run(); // Settle the enabled state
    }

    @AfterEach
    void cleanup() {
        CommandScheduler.getInstance().cancelAll();
        CommandScheduler.getInstance().unregisterAllSubsystems();
        DriverStationSim.setEnabled(false);
        DriverStationSim.notifyNewData();
    }

    // ── ShooterIOSim unit tests (pure logic, no scheduler needed) ─────────────

    @Test
    void simIO_setsVelocityOnBothMotors() {
        ShooterIOSim sim = new ShooterIOSim();
        ShooterIO.ShooterIOInputs inputs = new ShooterIO.ShooterIOInputs();

        sim.setVelocity(RotationsPerSecond.of(80.0));
        sim.updateInputs(inputs);

        assertEquals(80.0, inputs.motor1Velocity.in(RotationsPerSecond), 0.001);
        assertEquals(80.0, inputs.motor2Velocity.in(RotationsPerSecond), 0.001);
    }

    @Test
    void simIO_stopResetsVelocityToZero() {
        ShooterIOSim sim = new ShooterIOSim();
        ShooterIO.ShooterIOInputs inputs = new ShooterIO.ShooterIOInputs();

        sim.setVelocity(RotationsPerSecond.of(80.0));
        sim.stop();
        sim.updateInputs(inputs);

        assertEquals(0.0, inputs.motor1Velocity.in(RotationsPerSecond), 0.001);
        assertEquals(0.0, inputs.motor2Velocity.in(RotationsPerSecond), 0.001);
    }

    @Test
    void simIO_reportsMotorsConnected() {
        ShooterIOSim sim = new ShooterIOSim();
        ShooterIO.ShooterIOInputs inputs = new ShooterIO.ShooterIOInputs();
        sim.updateInputs(inputs);

        assertTrue(inputs.motor1Connected);
        assertTrue(inputs.motor2Connected);
    }

    // ── Shooter subsystem tests ───────────────────────────────────────────────

    @Test
    void shooter_initializesWithoutError() {
        Shooter shooter = new Shooter(new ShooterIOSim());
        assertNotNull(shooter);
    }

    @Test
    void shootCommand_spinsMotors() {
        ShooterIOSim simIO = new ShooterIOSim();
        Shooter shooter = new Shooter(simIO);
        ShooterIO.ShooterIOInputs inputs = new ShooterIO.ShooterIOInputs();

        // schedule() on Command is deprecated in 2026 — use the scheduler directly
        CommandScheduler.getInstance().schedule(shooter.shoot());
        CommandScheduler.getInstance().run();

        simIO.updateInputs(inputs);
        assertTrue(inputs.motor1Velocity.in(RotationsPerSecond) > 0,
            "Shooter should be spinning after shoot() is scheduled");
    }

    @Test
    void stopCommand_haltsMotorsAfterShooting() {
        ShooterIOSim simIO = new ShooterIOSim();
        Shooter shooter = new Shooter(simIO);
        ShooterIO.ShooterIOInputs inputs = new ShooterIO.ShooterIOInputs();

        simIO.setVelocity(RotationsPerSecond.of(80.0));

        CommandScheduler.getInstance().schedule(shooter.stopCommand());
        CommandScheduler.getInstance().run();

        simIO.updateInputs(inputs);
        assertEquals(0.0, inputs.motor1Velocity.in(RotationsPerSecond), 0.001,
            "Shooter should be stopped after stopCommand()");
    }
}
