package org.team11785.starforge.swerve.odometry;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** The estimator must beat WPILib's default at every kind of driving, not on average. */
class PoseEstimateComparisonTest {
  private static final int SEEDS = 5;
  private static final double NEVER = Double.NaN;
  private static final double[] ONE_CAMERA = {0.03};
  private static final double[] FAST_AND_SLOW_CAMERA = {0.02, 0.09};

  private static final double SOME_BAD = 0.02;
  private static final double NONE_BAD = 0.0;

  static Stream<DrivingScenario> scenarios() {
    return Stream.of(
        new DrivingScenario("parked, tag at 2.5 m", 0.0, false, NEVER, 2.5, ONE_CAMERA, SOME_BAD),
        new DrivingScenario("driving", 3.0, false, NEVER, 2.5, ONE_CAMERA, SOME_BAD),
        new DrivingScenario("driving and spinning", 3.0, true, NEVER, 2.5, ONE_CAMERA, SOME_BAD),
        new DrivingScenario("close tag", 2.0, true, NEVER, 1.0, ONE_CAMERA, SOME_BAD),
        new DrivingScenario("shoved", 2.0, false, 10.0, 2.5, ONE_CAMERA, SOME_BAD),
        new DrivingScenario("two cameras", 3.0, true, NEVER, 2.5, FAST_AND_SLOW_CAMERA, SOME_BAD),
        new DrivingScenario("clean camera", 3.0, true, NEVER, 2.5, ONE_CAMERA, NONE_BAD),
        new DrivingScenario("clean, close tag", 2.0, true, NEVER, 1.0, ONE_CAMERA, NONE_BAD));
  }

  @ParameterizedTest
  @MethodSource("scenarios")
  void beatsTheWpilibDefault(DrivingScenario scenario) {
    EstimatorError wpilib = averageError(scenario, false);
    EstimatorError starforge = averageError(scenario, true);

    System.out.printf(
        "%-22s WPILib %5.2f cm %5.2f deg   Starforge %5.2f cm %5.2f deg%n",
        scenario.name(),
        wpilib.centimeters(),
        wpilib.degrees(),
        starforge.centimeters(),
        starforge.degrees());
    assertTrue(starforge.centimeters() < wpilib.centimeters(), "position");
    assertTrue(starforge.degrees() < wpilib.degrees(), "heading");
  }

  private static EstimatorError averageError(DrivingScenario scenario, boolean starforge) {
    double centimeters = 0.0;
    double degrees = 0.0;
    for (int seed = 0; seed < SEEDS; seed++) {
      EstimatorError error = new EstimatorTrial(scenario, create(starforge), seed).run();
      centimeters += error.centimeters() / SEEDS;
      degrees += error.degrees() / SEEDS;
    }
    return new EstimatorError(centimeters, degrees);
  }

  private static EstimatorUnderTest create(boolean starforge) {
    return starforge
        ? new StarforgeEstimatorUnderTest(EstimatorTrial.kinematics(), EstimatorTrial.start())
        : new WpilibEstimatorUnderTest(EstimatorTrial.kinematics(), EstimatorTrial.start());
  }
}
