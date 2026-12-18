package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.homing.HomingSettings;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.superstructure.constraint.StowedBelowHeight;

/**
 * A Manta-like superstructure on the plain-Java sims: a two-stage elevator that boots above its
 * hard stop, a dispenser pivot riding its carriage and a tunnel roller. States are Stow, Intake,
 * L1-L4 and two algae heights; the dispenser must be stowed below {@link #SAFE_HEIGHT_METERS}.
 * Heights and angles are rounded from 6328's 2025 robot; the safe height is made up for the test.
 */
final class MantaLikeSuperstructure {
  static final double LOOP_SECONDS = 0.02;
  static final int NOT_REACHED = -1;
  static final double SAFE_HEIGHT_METERS = 0.40;
  static final double STOW_RADIANS = Math.toRadians(10.0);
  static final double STOWED_TOLERANCE_RADIANS = Math.toRadians(3.0);
  static final String RULE = "DispenserStowedLow";

  private static final double SETTLE_SECONDS = 0.04;
  private static final double EDGE_TIMEOUT_SECONDS = 3.0;
  private static final double BOOTED_ABOVE_STOP_METERS = 0.2;
  private static final double HOMING_VOLTS = -1.5;
  private static final double HOMING_STALL_AMPS = 20.0;
  private static final double HOMING_STALL_METERS_PER_SECOND = 0.01;
  private static final int HOMING_STALL_LOOPS = 5;
  private static final double HOMING_TIMEOUT_SECONDS = 2.0;
  private static final double TUNNEL_OFF_VOLTS = 0.0;
  private static final double TUNNEL_INTAKE_VOLTS = 1.5;
  private static final double INSTANT = 100.0;
  private static final double VOLTS_TOLERANCE = 0.01;
  private static final int SETUP_LOOPS = 75;

  final ElevatorConfig elevatorConfig = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
  final PivotConfig dispenserConfig = MantaLikeConfigs.pivot(ProfileShape.TRAPEZOID);
  final ElevatorIOSim elevatorIo =
      new ElevatorIOSim(
          elevatorConfig,
          SimEnvironment.nominal(),
          SimPlantOptions.IDEAL.withBootPositionOffset(BOOTED_ABOVE_STOP_METERS));
  final SimElevatorJoint elevator = new SimElevatorJoint(elevatorConfig, elevatorIo);
  final SimPivotJoint dispenser =
      new SimPivotJoint(
          dispenserConfig,
          new PivotIOSim(
              dispenserConfig,
              SimEnvironment.nominal(),
              SimPlantOptions.IDEAL,
              elevatorIo.carriageMotion()));
  final FakeJoint tunnel = new FakeJoint("Tunnel", TUNNEL_OFF_VOLTS, INSTANT, VOLTS_TOLERANCE);

  final SuperstructureState stow = state("Stow", 0.025, STOW_RADIANS, TUNNEL_OFF_VOLTS);
  final SuperstructureState intake = state("Intake", 0.0, STOW_RADIANS, TUNNEL_INTAKE_VOLTS);
  final SuperstructureState l1 = state("L1", 0.45, Math.toRadians(-10.0), TUNNEL_OFF_VOLTS);
  final SuperstructureState l2 = state("L2", 0.60, Math.toRadians(-20.0), TUNNEL_OFF_VOLTS);
  final SuperstructureState l3 = state("L3", 1.00, Math.toRadians(-20.0), TUNNEL_OFF_VOLTS);
  final SuperstructureState l4 = state("L4", 1.62, Math.toRadians(-48.0), TUNNEL_OFF_VOLTS);
  final SuperstructureState algaeLow =
      state("AlgaeLow", 0.90, Math.toRadians(-30.0), TUNNEL_OFF_VOLTS);
  final SuperstructureState algaeHigh =
      state("AlgaeHigh", 1.30, Math.toRadians(-30.0), TUNNEL_OFF_VOLTS);

  final FakeEnableState enable = new FakeEnableState();
  final RecordingAlarms alarms = new RecordingAlarms();
  final StateGraph graph = buildGraph();
  final GraphFollower follower =
      new GraphFollower(
          graph,
          stow,
          new SafetyConstraint[] {
            new StowedBelowHeight(
                RULE,
                elevator,
                SAFE_HEIGHT_METERS,
                dispenser,
                STOW_RADIANS,
                STOWED_TOLERANCE_RADIANS)
          },
          new TransitionTiming(SETTLE_SECONDS, EDGE_TIMEOUT_SECONDS),
          new HomingSequence(
              alarms,
              new MechanismHoming(
                  "Elevator",
                  elevator,
                  new HomingSettings(
                      HOMING_VOLTS,
                      HOMING_STALL_AMPS,
                      HOMING_STALL_METERS_PER_SECOND,
                      HOMING_STALL_LOOPS,
                      elevatorConfig.travel().minimum()),
                  HOMING_TIMEOUT_SECONDS,
                  OnHomingTimeout.STAY_UNHOMED)),
          enable,
          alarms);
  private double nowSeconds = 0.0;
  private int unsafeLoops = 0;

  /** The drive team sets the dispenser to stowed before the match, while the robot is disabled. */
  MantaLikeSuperstructure() {
    enable.setEnabled(false);
    dispenser.setGoal(STOW_RADIANS);
    for (int i = 0; i < SETUP_LOOPS; i++) {
      stepSims();
    }
    enable.setEnabled(true);
  }

  void loop() {
    stepSims();
    nowSeconds += LOOP_SECONDS;
    follower.update(nowSeconds);
    countUnsafe();
  }

  /** Loops until the follower is at the state; returns how many loops it took, or -1. */
  int loopUntilAt(SuperstructureState state, int maxLoops) {
    for (int i = 1; i <= maxLoops; i++) {
      loop();
      if (follower.isAt(state)) {
        return i;
      }
    }
    return NOT_REACHED;
  }

  int unsafeLoops() {
    return unsafeLoops;
  }

  private void stepSims() {
    elevator.updateInputs();
    dispenser.updateInputs();
    tunnel.step();
  }

  private StateGraph buildGraph() {
    EdgePlan elevatorThenDispenser = EdgePlan.first(elevator).then(dispenser);
    return new StateGraphBuilder(elevator, dispenser, tunnel)
        .state(stow)
        .state(intake)
        .state(l1)
        .state(l2)
        .state(l3)
        .state(l4)
        .state(algaeLow)
        .state(algaeHigh)
        .twoWay(stow, intake, EdgePlan.parallel())
        .twoWay(stow, l1, elevatorThenDispenser)
        .twoWay(stow, l2, elevatorThenDispenser)
        .twoWay(stow, l3, elevatorThenDispenser)
        .twoWay(stow, l4, elevatorThenDispenser)
        .twoWay(l2, l3, EdgePlan.parallel())
        .twoWay(l3, l4, EdgePlan.parallel())
        .twoWay(stow, algaeLow, elevatorThenDispenser)
        .twoWay(algaeLow, algaeHigh, EdgePlan.parallel())
        .build();
  }

  private void countUnsafe() {
    if (!follower.isHomed()) {
      return;
    }
    boolean low = elevator.position() < SAFE_HEIGHT_METERS;
    boolean out = Math.abs(dispenser.position() - STOW_RADIANS) > STOWED_TOLERANCE_RADIANS;
    if (low && out) {
      unsafeLoops++;
    }
  }

  private static SuperstructureState state(
      String name, double heightMeters, double dispenserRadians, double tunnelVolts) {
    return new SuperstructureState(name, heightMeters, dispenserRadians, tunnelVolts);
  }
}
