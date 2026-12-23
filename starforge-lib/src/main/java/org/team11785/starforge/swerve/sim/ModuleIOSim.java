package org.team11785.starforge.swerve.sim;

import static org.wpilib.units.Units.Amps;
import static org.wpilib.units.Units.Radians;
import static org.wpilib.units.Units.RadiansPerSecond;
import static org.wpilib.units.Units.Volts;

import org.ironmaple.simulation.drivesims.SwerveModuleSimulation;
import org.team11785.starforge.swerve.io.ModuleIO;
import org.team11785.starforge.swerve.io.ModuleIOInputs;
import org.team11785.starforge.swerve.steer.SteerControlSpec;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.units.measure.Angle;

/**
 * One maple-sim swerve module. The drive PID runs here at the loop rate and the steer loop on every
 * physics sub-tick, with the real robot's steer gains; both ask the simulated motors for a voltage
 * and maple-sim turns that into torque, wheel grip and slip on the field.
 */
public class ModuleIOSim implements ModuleIO {
  private static final double NO_INTEGRAL_GAIN = 0.0;

  private final SwerveModuleSimulation module;
  private final AveragingMotorController driveMotor;
  private final SubTickSteerController turnController;
  private final PIDController driveController;
  private final double driveStaticVolts;
  private final double driveKvVoltSecondsPerRadian;
  private final double driveKaVoltSecondsSqPerRadian;
  private boolean driveClosedLoop = false;
  private double driveFeedforwardVolts = 0.0;
  private double driveAppliedVolts = 0.0;

  public ModuleIOSim(
      SwerveModuleSimulation module,
      SwerveModuleSimSpec spec,
      SimDriveGains driveGains,
      SteerControlSpec steer) {
    this.module = module;
    driveStaticVolts = spec.driveFrictionVolts();
    driveKvVoltSecondsPerRadian = driveGains.kvVoltSecondsPerRadian();
    driveKaVoltSecondsSqPerRadian = driveGains.kaVoltSecondsSqPerRadian();
    driveController = new PIDController(driveGains.kp(), NO_INTEGRAL_GAIN, driveGains.kd());
    driveMotor =
        module.useDriveMotorController(
            new AveragingMotorController(
                module
                    .useGenericMotorControllerForDrive()
                    .withCurrentLimit(Amps.of(spec.driveCurrentLimitAmps())),
                new SupplyCurrentLimit(spec.driveMotor(), spec.driveSupplyLimitAmps())));
    turnController =
        module.useSteerMotorController(
            new SubTickSteerController(
                module.getSteerMotorConfigs().motor,
                Amps.of(spec.steerCurrentLimitAmps()),
                steer.gains(),
                steer.expoLimits()));
  }

  @Override
  public void updateInputs(ModuleIOInputs inputs) {
    runControlLoops();
    driveMotor.requestVoltage(Volts.of(driveAppliedVolts));
    updateDriveInputs(inputs);
    updateTurnInputs(inputs);
    updateOdometryInputs(inputs);
  }

  @Override
  public void setDriveOpenLoop(double output) {
    driveClosedLoop = false;
    driveAppliedVolts = output;
  }

  @Override
  public void setTurnOpenLoop(double output) {
    turnController.applyOpenLoop(output);
  }

  @Override
  public void setDriveVelocity(double velocityRadPerSec, double accelerationRadPerSecSq) {
    driveClosedLoop = true;
    driveFeedforwardVolts =
        driveStaticVolts * Math.signum(velocityRadPerSec)
            + driveKvVoltSecondsPerRadian * velocityRadPerSec
            + driveKaVoltSecondsSqPerRadian * accelerationRadPerSecSq;
    driveController.setSetpoint(velocityRadPerSec);
  }

  @Override
  public void setTurnPosition(Rotation2d rotation) {
    turnController.holdPosition(rotation.getRadians());
  }

  private void runControlLoops() {
    if (driveClosedLoop) {
      driveAppliedVolts =
          driveFeedforwardVolts + driveController.calculate(wheelVelocityRadPerSec());
    } else {
      driveController.reset();
    }
  }

  private void updateDriveInputs(ModuleIOInputs inputs) {
    inputs.driveConnected = true;
    inputs.drivePositionRad = module.getDriveWheelFinalPosition().in(Radians);
    inputs.driveVelocityRadPerSec = wheelVelocityRadPerSec();
    inputs.driveAppliedVolts = driveMotor.takeLoopAverageVolts();
    inputs.driveCurrentAmps = Math.abs(module.getDriveMotorStatorCurrent().in(Amps));
  }

  private void updateTurnInputs(ModuleIOInputs inputs) {
    inputs.turnConnected = true;
    inputs.turnEncoderConnected = true;
    inputs.turnAbsolutePosition = module.getSteerAbsoluteFacing();
    inputs.turnPosition = module.getSteerAbsoluteFacing();
    inputs.turnVelocityRadPerSec = module.getSteerAbsoluteEncoderVelocity().in(RadiansPerSecond);
    inputs.turnAppliedVolts = turnController.takeLoopAverageVolts();
    inputs.turnCurrentAmps = Math.abs(module.getSteerMotorStatorCurrent().in(Amps));
  }

  /** One sample per physics sub-tick, like the real high-rate odometry thread. */
  private void updateOdometryInputs(ModuleIOInputs inputs) {
    inputs.odometryTimestamps = SimOdometryTimestamps.forLastLoop();
    inputs.odometryDrivePositionsRad = toRadians(module.getCachedDriveWheelFinalPositions());
    inputs.odometryTurnPositions = module.getCachedSteerAbsolutePositions();
  }

  private double wheelVelocityRadPerSec() {
    return module.getDriveWheelFinalVelocity().in(RadiansPerSecond);
  }

  private static double[] toRadians(Angle[] angles) {
    double[] radians = new double[angles.length];
    for (int i = 0; i < angles.length; i++) {
      radians[i] = angles[i].in(Radians);
    }
    return radians;
  }
}
