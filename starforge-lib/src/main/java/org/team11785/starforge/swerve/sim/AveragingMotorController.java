package org.team11785.starforge.swerve.sim;

import static org.wpilib.units.Units.RadiansPerSecond;
import static org.wpilib.units.Units.Seconds;
import static org.wpilib.units.Units.Volts;

import org.ironmaple.simulation.SimulatedArena;
import org.ironmaple.simulation.motorsims.SimulatedBattery;
import org.ironmaple.simulation.motorsims.SimulatedMotorController;
import org.ironmaple.simulation.motorsims.SimulatedMotorController.GenericMotorController;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Voltage;

/**
 * maple-sim's generic motor controller, plus the average of the voltage it really applied over the
 * loop. The requested voltage is held for the whole loop, but a current limit can cut it on any
 * sub-tick, so the last sub-tick alone does not say what the motor saw.
 */
public class AveragingMotorController implements SimulatedMotorController {
  private final GenericMotorController motor;
  private final SupplyCurrentLimit supplyLimit;
  private final double subTickSeconds = SimulatedArena.getSimulationDt().in(Seconds);
  private final LoopVoltageAverage appliedVolts = new LoopVoltageAverage();

  public AveragingMotorController(GenericMotorController motor, SupplyCurrentLimit supplyLimit) {
    this.motor = motor;
    this.supplyLimit = supplyLimit;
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
    Voltage withinStatorLimit =
        motor.updateControlSignal(mechanismAngle, mechanismVelocity, encoderAngle, encoderVelocity);
    double applied =
        supplyLimit.limit(
            withinStatorLimit.in(Volts),
            encoderVelocity.in(RadiansPerSecond),
            SimulatedBattery.getBatteryVoltage().in(Volts));
    appliedVolts.add(applied, subTickSeconds);
    return Volts.of(applied);
  }
}
