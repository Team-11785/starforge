package org.team11785.starforge.hardware.rev;

import com.revrobotics.PersistMode;
import com.revrobotics.REVLibError;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkBase.ControlType;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkClosedLoopController.ArbFFUnits;
import com.revrobotics.spark.config.SparkBaseConfig;
import edu.wpi.first.math.filter.Debouncer;
import edu.wpi.first.math.filter.Debouncer.DebounceType;
import org.team11785.starforge.hardware.phoenix.HardLimitState;
import org.team11785.starforge.hardware.phoenix.NoHardLimitState;
import org.team11785.starforge.mechanism.config.CanMotorIds;
import org.team11785.starforge.mechanism.config.HardwareLimits;

/**
 * A leader Spark and its optional follower, the REV counterpart of {@code TalonFXMotorGroup}:
 * applies the configuration with retries, sends requests and reads the cached status frames once
 * per loop ({@link #sample()}), all in mechanism units and without allocating.
 *
 * <p>Spark getters return the last frame received; nothing needs a shared refresh. A failed read
 * sets the Spark's last error, which is what {@link #leaderConnected()} watches.
 */
public class SparkMotorGroup implements SparkSetpointSink {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final String APPLY_CONFIGURATION = "applying the configuration";
  private static final int FIRST_SLOT = 0;
  private static final double NO_ARBITRARY_FEEDFORWARD = 0.0;

  private final SparkBase leader;
  private final SparkClosedLoopController closedLoop;
  private final SparkFeedbackReader feedback;
  private final SparkFollowerMotor follower;
  private final SoftLimitBypass softLimitBypass;
  private final Debouncer connectedDebounce =
      new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.kFalling);
  private double position = 0.0;
  private double velocity = 0.0;
  private double appliedOutput = 0.0;
  private double busVolts = 0.0;
  private double statorCurrentAmps = 0.0;
  private double temperatureCelsius = 0.0;
  private boolean connected = false;

  public SparkMotorGroup(
      SparkGroupSpec spec, SparkBaseConfig configuration, SparkSettings settings) {
    CanMotorIds ids = spec.motors().ids();
    SparkControllerType type = spec.hardware().controller();
    leader = SparkDevices.create(type, ids.leaderId());
    SparkRetry retry = SparkRetry.forDevice(SparkDevices.kind(spec.role(), type), ids.leaderId());
    retry.retry(APPLY_CONFIGURATION, new SparkConfigurationAttempt(leader, configuration));
    closedLoop = leader.getClosedLoopController();
    feedback = createFeedback(spec.feedback(), retry);
    follower = createFollower(spec, settings);
    softLimitBypass =
        new SoftLimitBypass(new SparkSoftLimitToggle(leader, type), spec.softLimits().isBounded());
  }

  /** Reads every value this loop's inputs need, leader and follower. Call once per loop. */
  public void sample() {
    boolean ok = readFeedback();
    ok &= readOutput();
    connected = connectedDebounce.calculate(ok);
    follower.sample();
  }

  public void runVoltage(double volts) {
    softLimitBypass.restore();
    closedLoop.setSetpoint(volts, ControlType.kVoltage);
  }

  /** Voltage with the soft limits turned off until the next other request, for homing. */
  public void runVoltageIgnoringSoftLimits(double volts) {
    softLimitBypass.bypass();
    closedLoop.setSetpoint(volts, ControlType.kVoltage);
  }

  /** Velocity in mechanism units per second, with the slot 0 gains. */
  public void runVelocity(double unitsPerSecond) {
    send(unitsPerSecond, SparkSetpointKind.VELOCITY, FIRST_SLOT, NO_ARBITRARY_FEEDFORWARD);
  }

  @Override
  public void send(
      double setpoint, SparkSetpointKind kind, int slot, double arbitraryFeedforwardVolts) {
    softLimitBypass.restore();
    closedLoop.setSetpoint(
        setpoint,
        SparkControlTypes.of(kind),
        SparkBaseConfigTarget.slot(slot),
        arbitraryFeedforwardVolts,
        ArbFFUnits.kVoltage);
  }

  public void stop() {
    softLimitBypass.restore();
    leader.stopMotor();
  }

  public void resetPosition(double position) {
    feedback.resetPosition(position);
  }

  /**
   * The leader's data-port limit switches when any is configured; otherwise limits that never
   * assert.
   */
  public HardLimitState hardLimitState(HardwareLimits limits) {
    if (!limits.anyEnabled()) {
      return new NoHardLimitState();
    }
    return new SparkHardLimitState(leader);
  }

  /** Sends a partial configuration without waiting or persisting, for live tuning. */
  public void configureLive(SparkBaseConfig partial) {
    leader.configureAsync(
        partial, ResetMode.kNoResetSafeParameters, PersistMode.kNoPersistParameters);
  }

  public boolean leaderConnected() {
    return connected;
  }

  public boolean followerConnected() {
    return follower.connected();
  }

  public double position() {
    return position;
  }

  public double velocity() {
    return velocity;
  }

  public double appliedVolts() {
    return appliedOutput * busVolts;
  }

  /**
   * The Spark reports motor current only. Supply current is estimated from it as motor current
   * times the duty cycle, which ignores controller losses.
   */
  public double supplyCurrentAmps() {
    return statorCurrentAmps * Math.abs(appliedOutput);
  }

  public double statorCurrentAmps() {
    return statorCurrentAmps;
  }

  public double temperatureCelsius() {
    return temperatureCelsius;
  }

  public double followerStatorCurrentAmps() {
    return follower.statorCurrentAmps();
  }

  public double followerTemperatureCelsius() {
    return follower.temperatureCelsius();
  }

  private boolean readFeedback() {
    position = feedback.position();
    boolean ok = lastReadOk();
    velocity = feedback.velocity();
    return ok && lastReadOk();
  }

  private boolean readOutput() {
    appliedOutput = leader.getAppliedOutput();
    busVolts = leader.getBusVoltage();
    statorCurrentAmps = leader.getOutputCurrent();
    temperatureCelsius = leader.getMotorTemperature();
    return lastReadOk();
  }

  private boolean lastReadOk() {
    return leader.getLastError() == REVLibError.kOk;
  }

  private SparkFeedbackReader createFeedback(SparkFeedbackSensor sensor, SparkRetry retry) {
    if (sensor == SparkFeedbackSensor.DATA_PORT_ABSOLUTE) {
      return new AbsoluteEncoderReader(leader.getAbsoluteEncoder());
    }
    return new MotorEncoderReader(leader.getEncoder(), retry);
  }

  private static SparkFollowerMotor createFollower(SparkGroupSpec spec, SparkSettings settings) {
    if (!spec.motors().ids().hasFollower()) {
      return new NoSparkFollower();
    }
    return new SparkFollower(spec, settings);
  }
}
