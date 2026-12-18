package org.team11785.starforge.mechanism.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N2;
import edu.wpi.first.math.system.LinearSystem;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.config.Gearbox;

class FeedforwardFromModelTest {
  private static final double GRAVITY = 9.80665;
  private static final int TWO_MOTORS = 2;
  private static final double REDUCTION = 3.822;
  private static final double DRUM_RADIUS_METERS = 0.0254;
  private static final double MASS_KG = 8.16;
  private static final double VERTICAL = Math.PI / 2.0;
  private static final double MANTA_MAST_RADIANS = Math.toRadians(82.0);
  private static final double ARM_REDUCTION = 32.8;
  private static final double ARM_MOI = 0.02;
  private static final double ARM_MASS_KG = 2.7;
  private static final double ARM_CENTER_OF_MASS_METERS = 0.25;
  private static final double FLYWHEEL_MOI = 0.004;
  private static final double MANTA_ELEVATOR_KG_LOW = 0.30;
  private static final double MANTA_ELEVATOR_KG_HIGH = 0.37;
  private static final double RELATIVE_EPSILON = 1e-9;
  private static final int VELOCITY_ROW = 1;
  private static final int FLYWHEEL_ROW = 0;
  private static final int INPUT = 0;

  private final Gearbox elevatorGearbox =
      new Gearbox(DCMotor.getKrakenX60Foc(1), TWO_MOTORS, REDUCTION);
  private final Gearbox armGearbox = new Gearbox(DCMotor.getKrakenX60Foc(1), 1, ARM_REDUCTION);

  @Test
  void elevatorKvAndKaMatchWpilibStateSpaceModel() {
    ModelFeedforward model =
        FeedforwardFromModel.elevator(elevatorGearbox, DRUM_RADIUS_METERS, MASS_KG, VERTICAL);
    LinearSystem<N2, N1, N2> plant =
        LinearSystemId.createElevatorSystem(
            DCMotor.getKrakenX60Foc(TWO_MOTORS), MASS_KG, DRUM_RADIUS_METERS, REDUCTION);

    assertClose(kVOf(plant, VELOCITY_ROW), model.kV());
    assertClose(kAOf(plant, VELOCITY_ROW), model.kA());
  }

  @Test
  void elevatorKgHoldsTheWeightAlongTheMast() {
    ModelFeedforward vertical =
        FeedforwardFromModel.elevator(elevatorGearbox, DRUM_RADIUS_METERS, MASS_KG, VERTICAL);
    ModelFeedforward tilted =
        FeedforwardFromModel.elevator(
            elevatorGearbox, DRUM_RADIUS_METERS, MASS_KG, MANTA_MAST_RADIANS);

    assertClose(vertical.kA() * GRAVITY, vertical.kG());
    assertClose(vertical.kG() * Math.sin(MANTA_MAST_RADIANS), tilted.kG());
    assertTrue(tilted.kG() > MANTA_ELEVATOR_KG_LOW && tilted.kG() < MANTA_ELEVATOR_KG_HIGH);
  }

  @Test
  void armKvAndKaMatchWpilibStateSpaceModel() {
    ModelFeedforward model =
        FeedforwardFromModel.arm(armGearbox, ARM_MOI, ARM_MASS_KG, ARM_CENTER_OF_MASS_METERS);
    LinearSystem<N2, N1, N2> plant =
        LinearSystemId.createSingleJointedArmSystem(
            DCMotor.getKrakenX60Foc(1), ARM_MOI, ARM_REDUCTION);

    assertClose(kVOf(plant, VELOCITY_ROW), model.kV());
    assertClose(kAOf(plant, VELOCITY_ROW), model.kA());
  }

  @Test
  void armKgBalancesGravityTorqueAtHorizontal() {
    ModelFeedforward model =
        FeedforwardFromModel.arm(armGearbox, ARM_MOI, ARM_MASS_KG, ARM_CENTER_OF_MASS_METERS);
    double gravityTorque = ARM_MASS_KG * GRAVITY * ARM_CENTER_OF_MASS_METERS;
    double gravityAcceleration = gravityTorque / ARM_MOI;

    assertClose(model.kA() * gravityAcceleration, model.kG());
  }

  @Test
  void flywheelMatchesWpilibStateSpaceModelAndHasNoGravity() {
    Gearbox gearbox = new Gearbox(DCMotor.getKrakenX60Foc(1), TWO_MOTORS, 1.0);
    ModelFeedforward model = FeedforwardFromModel.flywheel(gearbox, FLYWHEEL_MOI);
    LinearSystem<N1, N1, N1> plant =
        LinearSystemId.createFlywheelSystem(DCMotor.getKrakenX60Foc(TWO_MOTORS), FLYWHEEL_MOI, 1.0);

    assertClose(
        -plant.getA(FLYWHEEL_ROW, FLYWHEEL_ROW) / plant.getB(FLYWHEEL_ROW, INPUT), model.kV());
    assertClose(1.0 / plant.getB(FLYWHEEL_ROW, INPUT), model.kA());
    assertEquals(0.0, model.kG());
  }

  private static double kVOf(LinearSystem<N2, N1, N2> plant, int row) {
    return -plant.getA(row, row) / plant.getB(row, INPUT);
  }

  private static double kAOf(LinearSystem<N2, N1, N2> plant, int row) {
    return 1.0 / plant.getB(row, INPUT);
  }

  private static void assertClose(double expected, double actual) {
    assertEquals(expected, actual, Math.abs(expected) * RELATIVE_EPSILON);
  }
}
