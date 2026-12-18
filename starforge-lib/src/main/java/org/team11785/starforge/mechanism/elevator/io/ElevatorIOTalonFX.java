package org.team11785.starforge.mechanism.elevator.io;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.GravityTypeValue;
import org.team11785.starforge.hardware.phoenix.HardLimitState;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXLiveConfig;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.ElevatorStages;

/**
 * Talon FX elevator. The sensor-to-mechanism ratio makes one Talon "rotation" one meter of travel,
 * so gains and Motion Magic limits are in meters. Each stage has its own gain slot; while a move
 * runs, the request is re-sent with the slot of the stage the carriage is in.
 */
public class ElevatorIOTalonFX implements ElevatorIO {
  private static final int EXPO_GAINS_SLOT = 0;

  private final MechanismUnits units;
  private final ElevatorStages stages;
  private final TalonFXMotorGroup motors;
  private final TalonFXLiveConfig liveConfig;
  private final HardLimitState hardLimits;
  private MechanismGains gains;
  private boolean runningProfile = false;
  private double goalRotations = 0.0;
  private int activeSlot = 0;

  public ElevatorIOTalonFX(ElevatorConfig config, PhoenixContext phoenix) {
    units = MechanismUnits.linear(config.motors().gearbox(), config.drumRadiusMeters());
    stages = config.stages();
    gains = config.gains();
    motors =
        new TalonFXMotorGroup(
            config.motors(), configuration(config, units), config.motion().shape(), phoenix);
    hardLimits = motors.hardLimitState(config.hardwareLimits(), phoenix);
    liveConfig =
        new TalonFXLiveConfig(motors.configurator(), units, GravityTypeValue.Elevator_Static);
    resetHeight(config.travel().minimum());
  }

  @Override
  public void updateInputs(ElevatorIOInputs inputs) {
    inputs.connected = motors.leaderConnected();
    inputs.followerConnected = motors.followerConnected();
    inputs.positionMeters = units.toUnits(motors.positionRotations());
    inputs.velocityMetersPerSecond = units.toUnits(motors.velocityRotationsPerSecond());
    inputs.appliedVolts = motors.appliedVolts();
    inputs.supplyCurrentAmps = motors.supplyCurrentAmps();
    inputs.statorCurrentAmps = motors.statorCurrentAmps();
    inputs.followerStatorCurrentAmps = motors.followerStatorCurrentAmps();
    inputs.temperatureCelsius = motors.temperatureCelsius();
    inputs.followerTemperatureCelsius = motors.followerTemperatureCelsius();
    inputs.forwardLimit = hardLimits.forwardAsserted();
    inputs.reverseLimit = hardLimits.reverseAsserted();
    followStage(inputs.positionMeters);
  }

  @Override
  public void runVoltage(double volts) {
    runningProfile = false;
    motors.runVoltage(volts);
  }

  @Override
  public void runHomingVoltage(double volts) {
    runningProfile = false;
    motors.runVoltageIgnoringSoftLimits(volts);
  }

  @Override
  public void runToHeight(double heightMeters) {
    runningProfile = true;
    goalRotations = units.toMechanismRotations(heightMeters);
    motors.runMotionMagic(goalRotations, activeSlot);
  }

  @Override
  public void stop() {
    runningProfile = false;
    motors.stop();
  }

  @Override
  public void resetHeight(double heightMeters) {
    motors.resetPosition(units.toMechanismRotations(heightMeters));
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    liveConfig.useMotion(constraints, stages.gainsFor(EXPO_GAINS_SLOT, gains));
  }

  @Override
  public void useGains(MechanismGains newGains) {
    gains = newGains;
    for (int slot = 0; slot < stages.count(); slot++) {
      liveConfig.useGains(slot, stages.gainsFor(slot, newGains));
    }
  }

  private void followStage(double heightMeters) {
    int stage = stages.stageAt(heightMeters);
    if (stage != activeSlot) {
      activeSlot = stage;
      if (runningProfile) {
        motors.runMotionMagic(goalRotations, activeSlot);
      }
    }
  }

  private static TalonFXConfiguration configuration(ElevatorConfig config, MechanismUnits units) {
    TalonFXConfiguration configuration =
        TalonFXConfigFactory.profiledPosition(
            config.motors(),
            units,
            config.stages().slotGains(config.gains()),
            GravityTypeValue.Elevator_Static,
            config.motion(),
            config.travel());
    TalonFXConfigFactory.fillHardwareLimits(configuration, config.hardwareLimits(), units);
    return configuration;
  }
}
