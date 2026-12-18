package org.team11785.starforge.mechanism.riocontrol;

import edu.wpi.first.math.controller.ProfiledPIDController;
import edu.wpi.first.math.trajectory.TrapezoidProfile;
import edu.wpi.first.math.trajectory.TrapezoidProfile.State;
import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.model.PositionFeedforward;

/**
 * A trapezoid-profiled PD loop with feedforward at the profile's setpoint, computed on the roboRIO
 * once per loop. Volts out, mechanism units in.
 */
public class RioProfiledPositionControl {
  private static final double NO_INTEGRAL = 0.0;

  private final ProfiledPIDController controller;
  private final PositionFeedforward feedforward;
  private final LiveGains gains;
  private final double loopPeriodSeconds;
  private double lastSetpointVelocity = 0.0;

  /**
   * @param gains the live gains the feedforward also reads, so {@link #useGains} updates both
   */
  public RioProfiledPositionControl(
      LiveGains gains,
      MotionConstraints motion,
      PositionFeedforward feedforward,
      double loopPeriodSeconds) {
    MechanismGains initial = gains.current();
    controller =
        new ProfiledPIDController(
            initial.kP(),
            NO_INTEGRAL,
            initial.kD(),
            new TrapezoidProfile.Constraints(motion.cruiseVelocity(), motion.acceleration()),
            loopPeriodSeconds);
    this.feedforward = feedforward;
    this.gains = gains;
    this.loopPeriodSeconds = loopPeriodSeconds;
  }

  /** Starts the profile from where the mechanism is now. */
  public void reset(double position, double velocity) {
    controller.reset(position, velocity);
    lastSetpointVelocity = velocity;
  }

  public void setGoal(double goal) {
    controller.setGoal(goal);
  }

  public double goal() {
    return controller.getGoal().position;
  }

  /** Advances the profile one loop and returns the volts to apply. */
  public double volts(double measuredPosition) {
    double feedback = controller.calculate(measuredPosition);
    State setpoint = controller.getSetpoint();
    double acceleration = (setpoint.velocity - lastSetpointVelocity) / loopPeriodSeconds;
    lastSetpointVelocity = setpoint.velocity;
    return feedback + feedforward.output(measuredPosition, setpoint.velocity, acceleration);
  }

  public void useGains(MechanismGains newGains) {
    gains.use(newGains);
    controller.setPID(newGains.kP(), NO_INTEGRAL, newGains.kD());
  }

  public void useMotion(MotionConstraints constraints) {
    controller.setConstraints(
        new TrapezoidProfile.Constraints(constraints.cruiseVelocity(), constraints.acceleration()));
  }
}
