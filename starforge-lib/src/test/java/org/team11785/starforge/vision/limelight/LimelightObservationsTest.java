package org.team11785.starforge.vision.limelight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.vision.PoseObservation;
import org.team11785.starforge.vision.PoseObservationType;
import org.team11785.starforge.vision.TargetObservation;
import org.wpilib.drivers.vision.limelight.Limelight;
import org.wpilib.drivers.vision.limelight.LimelightResults;

/** Frames go through WPILib's own decoder, so a renamed or re-scaled field fails here. */
class LimelightObservationsTest {
  private static final long RECEIVED_NANOSECONDS = 10_000_000_000L;
  private static final double RECEIVED_SECONDS = 10.0;
  private static final double CAPTURE_LATENCY_MS = 20.0;
  private static final double TARGETING_LATENCY_MS = 10.0;
  private static final double LATENCY_SECONDS = 0.030;
  private static final double AVERAGE_DISTANCE_METERS = 2.5;
  private static final double AMBIGUITY = 0.2;
  private static final double EPSILON = 1e-9;
  private static final double[] MEGATAG_1_POSE = {-3.0, 1.5, 0.0, 0.0, 0.0, 90.0};
  private static final double[] MEGATAG_2_POSE = {-3.1, 1.4, 0.0, 0.0, 0.0, 91.0};
  private static final double[] NO_POSE = {0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
  private static final int FIELDED = 1;
  private static final int NOT_FIELDED = 0;

  @Test
  void readsBothMegaTagPosesInTheCenteredFrame() {
    List<PoseObservation> observations = poses(frame(MEGATAG_1_POSE, FIELDED, FIELDED));

    assertEquals(2, observations.size());
    PoseObservation first = observations.get(0);
    assertEquals(PoseObservationType.MEGATAG_1, first.type());
    assertEquals(-3.0, first.pose().getX(), EPSILON);
    assertEquals(1.5, first.pose().getY(), EPSILON);
    assertEquals(90.0, first.pose().getRotation().toRotation2d().getDegrees(), EPSILON);
    assertEquals(2, first.tagCount());
    assertEquals(AVERAGE_DISTANCE_METERS, first.averageTagDistanceMeters(), EPSILON);
    assertEquals(PoseObservationType.MEGATAG_2, observations.get(1).type());
    assertEquals(-3.1, observations.get(1).pose().getX(), EPSILON);
  }

  @Test
  void timestampIsWhenTheImageWasTaken() {
    PoseObservation observation = poses(frame(MEGATAG_1_POSE, FIELDED)).get(0);

    assertEquals(RECEIVED_SECONDS - LATENCY_SECONDS, observation.timestampSeconds(), EPSILON);
  }

  @Test
  void onlyASingleTagMegaTag1PoseIsAmbiguous() {
    List<PoseObservation> oneTag = poses(frame(MEGATAG_1_POSE, FIELDED));
    List<PoseObservation> twoTags = poses(frame(MEGATAG_1_POSE, FIELDED, FIELDED));

    assertEquals(AMBIGUITY, oneTag.get(0).ambiguity(), EPSILON);
    assertEquals(0.0, oneTag.get(1).ambiguity(), EPSILON);
    assertEquals(0.0, twoTags.get(0).ambiguity(), EPSILON);
  }

  @Test
  void anAlgorithmWithoutAPoseAddsNothing() {
    List<PoseObservation> observations = poses(frame(NO_POSE, FIELDED));

    assertEquals(1, observations.size());
    assertEquals(PoseObservationType.MEGATAG_2, observations.get(0).type());
  }

  @Test
  void tagsThatAreNotOnTheFieldMapAreIgnored() {
    LimelightResults frame = frame(MEGATAG_1_POSE, NOT_FIELDED);
    List<Integer> ids = new ArrayList<>();
    LimelightObservations.addTagIds(frame, ids);

    assertTrue(poses(frame).isEmpty());
    assertTrue(ids.isEmpty());
  }

  @Test
  void listsTheFieldTagIds() {
    List<Integer> ids = new ArrayList<>();
    LimelightObservations.addTagIds(frame(MEGATAG_1_POSE, FIELDED, NOT_FIELDED, FIELDED), ids);

    assertEquals(List.of(1, 3), ids);
  }

  @Test
  void targetAnglesComeFromTheCrosshair() {
    TargetObservation target = LimelightObservations.target(frame(MEGATAG_1_POSE, FIELDED));

    assertEquals(4.0, target.tx().getDegrees(), EPSILON);
    assertEquals(-2.0, target.ty().getDegrees(), EPSILON);
  }

  private static List<PoseObservation> poses(LimelightResults frame) {
    List<PoseObservation> observations = new ArrayList<>();
    LimelightObservations.addPoses(frame, observations);
    return observations;
  }

  /** A frame with one tag per flag, numbered from 1. */
  private static LimelightResults frame(double[] megaTag1Pose, int... fieldedFlags) {
    MessagePackWriter writer =
        new MessagePackWriter()
            .map(9)
            .entry("v", 1)
            .entry("cl", CAPTURE_LATENCY_MS)
            .entry("tl", TARGETING_LATENCY_MS)
            .entry("tx", 4.0)
            .entry("ty", -2.0)
            .entry("botpose", megaTag1Pose)
            .entry("botpose_orb", MEGATAG_2_POSE)
            .entry("botpose_avgdist", AVERAGE_DISTANCE_METERS)
            .text("Fiducial")
            .array(fieldedFlags.length);
    for (int i = 0; i < fieldedFlags.length; i++) {
      writer.map(3).entry("fID", i + 1).entry("ambig", AMBIGUITY).entry("fielded", fieldedFlags[i]);
    }
    LimelightResults results = Limelight.decode(writer.toBytes(), RECEIVED_NANOSECONDS);
    assertEquals("", results.error);
    return results;
  }
}
