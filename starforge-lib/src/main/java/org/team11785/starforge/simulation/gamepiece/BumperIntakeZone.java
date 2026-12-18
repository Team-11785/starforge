package org.team11785.starforge.simulation.gamepiece;

import static edu.wpi.first.units.Units.Meters;

import org.ironmaple.simulation.IntakeSimulation;
import org.ironmaple.simulation.SimulatedArena;
import org.ironmaple.simulation.drivesims.AbstractDriveTrainSimulation;

/**
 * maple-sim's over-the-bumper intake as an {@link IntakeZone}: while it runs, pieces of its type
 * that touch it leave the field and are counted inside it.
 */
public class BumperIntakeZone implements IntakeZone {
  private final IntakeSimulation intake;

  public BumperIntakeZone(
      IntakeZoneSpec spec, AbstractDriveTrainSimulation drivetrain, SimulatedArena arena) {
    intake =
        IntakeSimulation.OverTheBumperIntake(
            spec.pieceType(),
            drivetrain,
            Meters.of(spec.widthMeters()),
            Meters.of(spec.reachMeters()),
            spec.side(),
            spec.capacity());
    intake.register(arena);
  }

  @Override
  public void run(boolean collecting) {
    if (collecting) {
      intake.startIntake();
    } else {
      intake.stopIntake();
    }
  }

  @Override
  public boolean takePiece() {
    return intake.obtainGamePieceFromIntake();
  }
}
