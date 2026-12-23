package org.team11785.starforge.mechanism.roller;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.enable.DriverStationEnableState;
import org.team11785.starforge.mechanism.enable.EnableState;
import org.team11785.starforge.mechanism.enable.HoldOnEnable;
import org.team11785.starforge.mechanism.roller.io.RollerIO;
import org.team11785.starforge.mechanism.roller.io.RollerIOInputsAutoLogged;
import org.team11785.starforge.mechanism.tunable.TunableGains;
import org.team11785.starforge.mechanism.voltagetest.VoltageTestable;
import org.wpilib.command2.SubsystemBase;

/**
 * A roller that knows whether it holds a game piece. On enable it stops until a command runs it.
 */
public class Roller extends SubsystemBase implements VoltageTestable {
  private static final double NO_POSITION = 0.0;
  private static final double STILL = 0.0;

  private final RollerIO io;
  private final PieceDetector pieceDetector;
  private final HoldOnEnable holdOnEnable;
  private final TunableGains gains;
  private final String name;
  private final RollerIOInputsAutoLogged inputs = new RollerIOInputsAutoLogged();
  private final String hasPieceKey;
  private final String runningKey;
  private boolean hasPiece = false;
  private boolean running = false;

  public Roller(RollerConfig config, RollerIO io, PieceDetector pieceDetector) {
    this(
        config,
        io,
        pieceDetector,
        new DriverStationEnableState(),
        TunableGains.fixed(config.gains()));
  }

  public Roller(
      RollerConfig config,
      RollerIO io,
      PieceDetector pieceDetector,
      EnableState enableState,
      TunableGains gains) {
    super(config.name());
    this.io = io;
    this.pieceDetector = pieceDetector;
    this.gains = gains;
    holdOnEnable = new HoldOnEnable(enableState);
    name = config.name();
    hasPieceKey = config.name() + "/HasPiece";
    runningKey = config.name() + "/Running";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(name, inputs);
    if (holdOnEnable.shouldHold()) {
      stop();
    }
    if (gains.changed()) {
      io.useGains(gains.gains());
    }
    hasPiece = pieceDetector.detect(inputs);
    Logger.recordOutput(hasPieceKey, hasPiece);
    Logger.recordOutput(runningKey, running);
  }

  @Override
  public void runVoltage(double volts) {
    holdOnEnable.commanded();
    running = volts != STILL;
    io.runVoltage(volts);
  }

  public void runVelocity(double radiansPerSecond) {
    holdOnEnable.commanded();
    running = radiansPerSecond != STILL;
    io.runVelocity(radiansPerSecond);
  }

  @Override
  public void stop() {
    holdOnEnable.commanded();
    running = false;
    io.stop();
  }

  public boolean hasPiece() {
    return hasPiece;
  }

  /** Whether it was last told to run (a non-zero voltage or velocity) rather than stop. */
  public boolean isRunning() {
    return running;
  }

  public double appliedVolts() {
    return inputs.appliedVolts;
  }

  public double velocityRadiansPerSecond() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public void holdStepValue(double radiansPerSecond) {
    runVelocity(radiansPerSecond);
  }

  @Override
  public double measuredStepValue() {
    return velocityRadiansPerSecond();
  }

  @Override
  public double testPosition() {
    return NO_POSITION;
  }

  @Override
  public double testVelocity() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public SoftLimits testTravel() {
    return SoftLimits.UNLIMITED;
  }
}
