package org.team11785.starforge.swerve.sim;

import static edu.wpi.first.units.Units.Seconds;
import static edu.wpi.first.units.Units.Volts;

import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Voltage;
import org.ironmaple.simulation.SimulatedArena;
import org.ironmaple.simulation.motorsims.SimulatedMotorController;
import org.ironmaple.simulation.motorsims.SimulatedMotorController.GenericMotorController;

/**
 * maple-sim's generic motor controller, plus the average of the voltage it really applied over the
 * loop. The requested voltage is held for the whole loop, but the stator current limit can cut it
 * on any sub-tick, so the last sub-tick alone does not say what the motor saw.
 */
public class AveragingMotorController implements SimulatedMotorController {
  private final GenericMotorController motor;
  private final double subTickSeconds = SimulatedArena.getSimulationDt().in(Seconds);
  private final LoopVoltageAverage appliedVolts = new LoopVoltageAverage();

  public AveragingMotorController(GenericMotorController motor) {
    this.motor = motor;
  }

  public void requestVoltage(Voltage voltage) {
    motor.requestVoltage(voltage);
  }

  /** The applied voltage averaged over the sub-ticks since the last call. */
  public double takeLoopAverageVolts() {
    return appliedVolts.takeLoopAverage();
  }

  @Override
  public Voltage updateControlSignal(
      Angle mechanismAngle,
      AngularVelocity mechanismVelocity,
      Angle encoderAngle,
      AngularVelocity encoderVelocity) {
    Voltage applied =
        motor.updateControlSignal(mechanismAngle, mechanismVelocity, encoderAngle, encoderVelocity);
    appliedVolts.add(applied.in(Volts), subTickSeconds);
    return applied;
  }
}
