package org.team11785.starforge.superstructure;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.geometry.Translation3d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import org.team11785.starforge.aiming.HubShooter;
import org.team11785.starforge.aiming.ShootOnTheMove;
import org.team11785.starforge.aiming.ShotAimer;
import org.team11785.starforge.aiming.VirtualTargetSettings;
import org.team11785.starforge.aiming.ready.ReadyGateSettings;
import org.team11785.starforge.aiming.sim.ShotExitPose;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOSim;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.turret.TurretTestConfigs;
import org.team11785.starforge.mechanism.turret.io.TurretIOSim;
import org.team11785.starforge.simulation.gamepiece.LaunchKinematics;
import org.team11785.starforge.simulation.gamepiece.ProjectileStart;

/**
 * The page 28 example: a turret, a hood and a flywheel in one superstructure with two states. STOW
 * parks them; SHOOTING sets every joint to {@link ShotFollower#FOLLOW_THE_SHOT}, so each loop they
 * take their goals from the {@link ShotAimer}'s live solution while the robot drives. The robot is
 * plain kinematics at a set field velocity. Test code, not robot API: a robot writes the same
 * wiring with its own joints.
 */
final class TurretShooterSuperstructure {
  static final double LOOP_SECONDS = 0.02;
  static final int NOT_REACHED = -1;

  private static final double STOW_TURRET_RADIANS = 0.0;
  private static final double STOPPED = 0.0;
  private static final double SETTLE_SECONDS = 0.04;
  private static final double EDGE_TIMEOUT_SECONDS = 3.0;
  private static final Translation2d TURRET_ON_ROBOT = new Translation2d(-0.15, 0.1);
  private static final Translation3d EXIT_ON_ROBOT =
      new Translation3d(
          TURRET_ON_ROBOT.getX(), TURRET_ON_ROBOT.getY(), HubShooter.EXIT_HEIGHT_METERS);
  static final ReadyGateSettings GATE =
      new ReadyGateSettings(8.0, Math.toRadians(1.0), 0.5, Math.toRadians(0.5), 3.0, 4.0, 0.1);

  final SimTurretShotJoint turret =
      new SimTurretShotJoint(
          TurretTestConfigs.turret(),
          new TurretIOSim(TurretTestConfigs.turret(), SimEnvironment.nominal()));
  final SimHoodShotJoint hood =
      new SimHoodShotJoint(
          HubShooter.hoodPivot(), new PivotIOSim(HubShooter.hoodPivot(), SimEnvironment.nominal()));
  final SimFlywheelShotJoint flywheel =
      new SimFlywheelShotJoint(
          MantaLikeConfigs.flywheel(),
          new FlywheelIOSim(MantaLikeConfigs.flywheel(), SimEnvironment.nominal()));
  final ShotFollower[] followers = {turret, hood, flywheel};

  final SuperstructureState stow =
      new SuperstructureState(
          "Stow", STOW_TURRET_RADIANS, HubShooter.HOOD_STEEPEST_RADIANS, STOPPED);
  final SuperstructureState shooting =
      new SuperstructureState(
          "Shooting",
          ShotFollower.FOLLOW_THE_SHOT,
          ShotFollower.FOLLOW_THE_SHOT,
          ShotFollower.FOLLOW_THE_SHOT);

  final BlockerHistory blockers = new BlockerHistory();
  final ShotAimer aimer =
      ShotAimer.standard(
          new ShootOnTheMove(
              HubShooter.map(),
              HubShooter.target(),
              TURRET_ON_ROBOT,
              VirtualTargetSettings.DEFAULT),
          GATE,
          new SimShooterMeasurements(turret, hood, flywheel),
          blockers);
  final GraphFollower follower =
      new GraphFollower(
          new StateGraphBuilder(turret, hood, flywheel)
              .state(stow)
              .state(shooting)
              .twoWay(stow, shooting, EdgePlan.parallel())
              .build(),
          stow,
          new SafetyConstraint[] {},
          new TransitionTiming(SETTLE_SECONDS, EDGE_TIMEOUT_SECONDS),
          new HomingSequence(new RecordingAlarms()),
          new FakeEnableState(),
          new RecordingAlarms());

  private Pose2d robot;
  private ChassisSpeeds fieldSpeeds = new ChassisSpeeds();
  private double nowSeconds = 0.0;

  TurretShooterSuperstructure(Pose2d start) {
    robot = start;
  }

  void drive(ChassisSpeeds newFieldSpeeds) {
    fieldSpeeds = newFieldSpeeds;
  }

  void loop() {
    turret.updateInputs();
    hood.updateInputs();
    flywheel.updateInputs();
    moveRobot();
    aimer.update(robot, fieldSpeeds, LOOP_SECONDS);
    for (ShotFollower joint : followers) {
      joint.follow(aimer.solution(), robot, fieldSpeeds);
    }
    nowSeconds += LOOP_SECONDS;
    follower.update(nowSeconds);
  }

  /** Loops until the gate opens; returns how many loops it took, or -1. */
  int loopUntilReady(int maxLoops) {
    for (int i = 1; i <= maxLoops; i++) {
      loop();
      if (aimer.ready()) {
        return i;
      }
    }
    return NOT_REACHED;
  }

  /** The piece as it would leave now, from the measured turret, hood and flywheel. */
  ProjectileStart fire() {
    return LaunchKinematics.start(
        robot,
        fieldSpeeds,
        ShotExitPose.on(EXIT_ON_ROBOT, turret.yawOnRobotRadians(), hood.position()),
        flywheel.position() * HubShooter.EXIT_SPEED_PER_FLYWHEEL_SPEED);
  }

  private void moveRobot() {
    robot =
        new Pose2d(
            robot.getX() + fieldSpeeds.vxMetersPerSecond * LOOP_SECONDS,
            robot.getY() + fieldSpeeds.vyMetersPerSecond * LOOP_SECONDS,
            robot
                .getRotation()
                .plus(new Rotation2d(fieldSpeeds.omegaRadiansPerSecond * LOOP_SECONDS)));
  }
}
