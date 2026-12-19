package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfigurator;
import com.ctre.phoenix6.controls.NeutralOut;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.math.filter.Debouncer;
import edu.wpi.first.math.filter.Debouncer.DebounceType;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Temperature;
import edu.wpi.first.units.measure.Voltage;
import org.team11785.starforge.mechanism.config.CanMotorIds;
import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.ProfileShape;

/**
 * A leader Talon FX and its optional follower: applies the configuration, registers the signals for
 * the shared once-per-loop refresh and offers allocation-free control and readings in mechanism
 * rotations.
 */
public class TalonFXMotorGroup {
  private static final double DISCONNECT_DEBOUNCE_SECONDS = 0.5;
  private static final int FIRST_SLOT = 0;
  private static final String LEADER_KIND = "Talon FX";

  private final TalonFX leader;
  private final String busName;
  private final PhoenixRetry retry;
  private final FollowerMotor follower;
  private final StatusSignal<Angle> position;
  private final StatusSignal<AngularVelocity> velocity;
  private final StatusSignal<Voltage> appliedVolts;
  private final StatusSignal<Current> supplyCurrent;
  private final StatusSignal<Current> statorCurrent;
  private final StatusSignal<Temperature> temperature;
  private final BaseStatusSignal[] controlSignals;
  private final BaseStatusSignal[] healthSignals;
  private final BaseStatusSignal[] allSignals;
  private final Debouncer connectedDebounce =
      new Debouncer(DISCONNECT_DEBOUNCE_SECONDS, DebounceType.kFalling);
  private final VoltageOut voltageRequest;
  private final VoltageOut homingVoltageRequest;
  private final VelocityRequest velocityRequest;
  private final NeutralOut neutralRequest = new NeutralOut();
  private final MotionMagicRequest motionMagicRequest;
  private final PositionRequest positionRequest;

  /** A group that never runs Motion Magic (flywheels, rollers). */
  public TalonFXMotorGroup(
      MotorGroupConfig motors, TalonFXConfiguration configuration, PhoenixContext phoenix) {
    this(motors, configuration, ProfileShape.TRAPEZOID, phoenix);
  }

  public TalonFXMotorGroup(
      MotorGroupConfig motors,
      TalonFXConfiguration configuration,
      ProfileShape profileShape,
      PhoenixContext phoenix) {
    CanMotorIds ids = motors.ids();
    boolean useFoc = phoenix.settings().useFoc();
    leader = new TalonFX(ids.leaderId(), new CANBus(ids.busName()));
    busName = ids.busName();
    retry = PhoenixRetry.forDevice(LEADER_KIND, ids.leaderId(), ids.busName());
    retry.applyConfiguration(leader, configuration);
    follower = createFollower(motors, phoenix);
    voltageRequest = new VoltageOut(0.0).withEnableFOC(useFoc);
    homingVoltageRequest = new VoltageOut(0.0).withEnableFOC(useFoc).withIgnoreSoftwareLimits(true);
    velocityRequest = VelocityRequests.forOutput(motors.output(), useFoc);
    motionMagicRequest = MotionMagicRequests.forShape(profileShape, motors.output(), useFoc);
    positionRequest = PositionRequests.forOutput(motors.output(), useFoc);

    position = leader.getPosition();
    velocity = leader.getVelocity();
    appliedVolts = leader.getMotorVoltage();
    supplyCurrent = leader.getSupplyCurrent();
    statorCurrent = leader.getStatorCurrent();
    temperature = leader.getDeviceTemp();
    controlSignals = new BaseStatusSignal[] {position, velocity, appliedVolts};
    healthSignals = new BaseStatusSignal[] {supplyCurrent, statorCurrent, temperature};
    allSignals =
        new BaseStatusSignal[] {
          position, velocity, appliedVolts, supplyCurrent, statorCurrent, temperature
        };
    configureSignals(ids, phoenix);
  }

  public void runVoltage(double volts) {
    leader.setControl(voltageRequest.withOutput(volts));
  }

  /** Voltage with the soft limits ignored, for driving into a hard stop when homing. */
  public void runVoltageIgnoringSoftLimits(double volts) {
    leader.setControl(homingVoltageRequest.withOutput(volts));
  }

  public void runVelocity(double mechanismRotationsPerSecond) {
    leader.setControl(velocityRequest.at(mechanismRotationsPerSecond));
  }

  public void runMotionMagic(double mechanismRotations) {
    runMotionMagic(mechanismRotations, FIRST_SLOT);
  }

  public void runMotionMagic(double mechanismRotations, int slot) {
    leader.setControl(motionMagicRequest.toward(mechanismRotations, slot));
  }

  /** Position closed loop on slot 0 with kV times the velocity added, for a moving target. */
  public void runPosition(double mechanismRotations, double mechanismRotationsPerSecond) {
    leader.setControl(positionRequest.at(mechanismRotations, mechanismRotationsPerSecond));
  }

  /**
   * The leader's hardware-limit state: its fault signals join the shared refresh when any limit is
   * configured; otherwise nothing is registered and the limits never assert.
   */
  public HardLimitState hardLimitState(HardwareLimits limits, PhoenixContext phoenix) {
    if (!limits.anyEnabled()) {
      return new NoHardLimitState();
    }
    return new TalonFXHardLimitSignals(leader, busName, phoenix);
  }

  /** The leader's configurator, for live gain and constraint changes. */
  public TalonFXConfigurator configurator() {
    return leader.getConfigurator();
  }

  public void stop() {
    leader.setControl(neutralRequest);
  }

  public void resetPosition(double mechanismRotations) {
    retry.setPosition(leader, mechanismRotations);
  }

  public boolean leaderConnected() {
    return connectedDebounce.calculate(BaseStatusSignal.isAllGood(allSignals));
  }

  public boolean followerConnected() {
    return follower.connected();
  }

  public double positionRotations() {
    return position.getValueAsDouble();
  }

  public double velocityRotationsPerSecond() {
    return velocity.getValueAsDouble();
  }

  public double appliedVolts() {
    return appliedVolts.getValueAsDouble();
  }

  public double supplyCurrentAmps() {
    return supplyCurrent.getValueAsDouble();
  }

  public double statorCurrentAmps() {
    return statorCurrent.getValueAsDouble();
  }

  public double temperatureCelsius() {
    return temperature.getValueAsDouble();
  }

  public double followerStatorCurrentAmps() {
    return follower.statorCurrentAmps();
  }

  public double followerTemperatureCelsius() {
    return follower.temperatureCelsius();
  }

  private void configureSignals(CanMotorIds ids, PhoenixContext phoenix) {
    BaseStatusSignal.setUpdateFrequencyForAll(phoenix.settings().controlSignalHz(), controlSignals);
    BaseStatusSignal.setUpdateFrequencyForAll(phoenix.settings().healthSignalHz(), healthSignals);
    ParentDevice.optimizeBusUtilizationForAll(leader);
    phoenix.signals().register(ids.busName(), allSignals);
  }

  private static FollowerMotor createFollower(MotorGroupConfig motors, PhoenixContext phoenix) {
    if (!motors.ids().hasFollower()) {
      return new NoFollower();
    }
    return new TalonFXFollower(motors, phoenix);
  }
}
