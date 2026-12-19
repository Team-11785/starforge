package org.team11785.starforge.operator.chargedup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.field.FakeAlliance;
import org.team11785.starforge.field.MirroredFieldSymmetry;
import org.team11785.starforge.operator.OperatorSelection;
import org.team11785.starforge.operator.OperatorTargeting;
import org.team11785.starforge.operator.StatesByName;
import org.team11785.starforge.operator.SteppedTestClock;
import org.team11785.starforge.operator.io.OperatorSelectionIOInputs;
import org.team11785.starforge.operator.io.OperatorSelectionIOSim;
import org.team11785.starforge.operator.io.ScriptedSelection;
import org.team11785.starforge.operator.status.FakeStatusSources;
import org.team11785.starforge.operator.status.GraphFollowerStatus;
import org.team11785.starforge.operator.status.OperatorStatusPublisher;
import org.team11785.starforge.operator.status.RecordingStatusOutput;
import org.team11785.starforge.sensor.NoInputsLog;
import org.team11785.starforge.swerve.align.AlignConstraints;
import org.team11785.starforge.swerve.align.AlignGains;
import org.team11785.starforge.swerve.align.AlignTolerance;
import org.team11785.starforge.swerve.align.DriveToPoseController;
import org.team11785.starforge.swerve.align.FixedAlignConstraints;

/**
 * A red 2023 robot in the middle of the field. A scripted operator picks the high cone node in
 * column 3 (one choice refused first: a cube on a cone node). The selection becomes a
 * superstructure request and a drive-to-pose goal; the arm reaches ConeHigh, the drive reaches the
 * mirrored node pose, and the app is told "at state" and "aligned".
 */
class ChargedUpOperatorSimTest {
  private static final int MAX_LOOPS = 400;
  private static final double POSITION_TOLERANCE_METERS = 0.03;
  private static final double HEADING_TOLERANCE_DEGREES = 2.0;
  private static final Pose2d START = new Pose2d(11.0, 3.5, Rotation2d.kZero);
  private static final String TARGET = ChargedUpGrid.targetId(2, ChargedUpGrid.HIGH_ROW);
  private static final List<ScriptedSelection> SCRIPT =
      List.of(
          new ScriptedSelection(0.1, TARGET, ChargedUpGrid.CUBE),
          new ScriptedSelection(0.2, TARGET, ChargedUpGrid.CONE));

  private final SteppedTestClock clock = new SteppedTestClock();
  private final ChargedUpSuperstructure arm = new ChargedUpSuperstructure();
  private final OperatorSelection selection =
      new OperatorSelection(
          ChargedUpGrid.build(),
          new OperatorSelectionIOSim(SCRIPT, clock),
          new OperatorSelectionIOInputs(),
          new NoInputsLog());
  private final MirroredFieldSymmetry symmetry =
      new MirroredFieldSymmetry(ChargedUpGrid.fieldLayout().getFieldLength());
  private final OperatorTargeting targeting =
      new OperatorTargeting(
          selection, symmetry, new FakeAlliance(true), new StatesByName(arm.graph), arm.stow);
  private final DriveToPoseController drive =
      new DriveToPoseController(
          AlignGains.defaults(),
          AlignTolerance.defaults(),
          new FixedAlignConstraints(AlignConstraints.fast()));
  private final RecordingStatusOutput app = new RecordingStatusOutput();
  private final OperatorStatusPublisher publisher =
      new OperatorStatusPublisher(
          FakeStatusSources.of(
              selection,
              targeting.filled(),
              new GraphFollowerStatus(arm.follower),
              new ControllerAtGoal(drive)),
          app);
  private Pose2d pose = START;
  private boolean driving = false;

  @Test
  void selectionDrivesTheArmAndTheRobotToTheNode() {
    int loops = runUntilScored();

    assertTrue(loops < MAX_LOOPS, "never reached the node");
    assertEquals(ChargedUpGrid.CONE_HIGH_STATE, arm.follower.current().name());
    assertEquals(1, selection.rejectedCount());
    Pose2d node = symmetry.flip(selection.target().bluePose());
    assertEquals(
        0.0, pose.getTranslation().getDistance(node.getTranslation()), POSITION_TOLERANCE_METERS);
    assertEquals(
        0.0, pose.getRotation().minus(node.getRotation()).getDegrees(), HEADING_TOLERANCE_DEGREES);
    assertTrue(app.calls().contains("selected C3-High Cone"));
    assertTrue(app.calls().contains("superstructure IDLE ConeHigh ConeHigh true"));
    assertTrue(app.calls().contains("aligned true"));
  }

  private int runUntilScored() {
    for (int loop = 1; loop <= MAX_LOOPS; loop++) {
      runLoop();
      if (driving && drive.atGoal() && arm.follower.isAt(targeting.state().state())) {
        publisher.update();
        return loop;
      }
    }
    return MAX_LOOPS;
  }

  private void runLoop() {
    clock.step();
    selection.refresh();
    if (selection.changedThisLoop()) {
      arm.follower.request(targeting.state().state());
      drive.reset(pose, new ChassisSpeeds(), targeting.goal().goal(pose));
      driving = true;
    }
    arm.loop();
    if (driving) {
      ChassisSpeeds speeds = drive.calculate(pose, ChargedUpSuperstructure.LOOP_SECONDS);
      pose = integrate(pose, speeds);
    }
    publisher.update();
  }

  private static Pose2d integrate(Pose2d from, ChassisSpeeds fieldSpeeds) {
    double dt = ChargedUpSuperstructure.LOOP_SECONDS;
    return new Pose2d(
        from.getX() + fieldSpeeds.vxMetersPerSecond * dt,
        from.getY() + fieldSpeeds.vyMetersPerSecond * dt,
        from.getRotation().plus(new Rotation2d(fieldSpeeds.omegaRadiansPerSecond * dt)));
  }
}
