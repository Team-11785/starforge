package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.CurrentLimits;

/**
 * Keeps the simulated battery (supply) current within the limit, like a Talon FX: supply current is
 * the stator current times the duty cycle, so the voltage is bounded where V·(V − back-EMF) /
 * (R·battery) reaches the limit. After the limit has been active for the lower-limit time it drops
 * to the lower limit until the draw falls below it.
 */
public class SupplyCurrentClamp {
  private static final double HALF = 0.5;
  private static final double FOUR = 4.0;
  private static final double NOT_LIMITED_SECONDS = 0.0;

  private final SimPlant plant;
  private final CurrentLimits limits;
  private final int motorCount;
  private double secondsLimited = NOT_LIMITED_SECONDS;

  public SupplyCurrentClamp(SimPlant plant, CurrentLimits limits, int motorCount) {
    this.plant = plant;
    this.limits = limits;
    this.motorCount = motorCount;
  }

  public double clamp(double volts, double batteryVolts, double dtSeconds) {
    double backEmf = plant.backEmfVolts();
    double reach =
        activeLimitPerMotor() * motorCount * plant.windingResistanceOhms() * batteryVolts;
    double spread = Math.sqrt(backEmf * backEmf + FOUR * reach);
    double clamped =
        Math.max(HALF * (backEmf - spread), Math.min(HALF * (backEmf + spread), volts));
    track(clamped != volts, supplyAmpsPerMotor(clamped, backEmf, batteryVolts), dtSeconds);
    return clamped;
  }

  /** The supply limit in force now: the regular one, or the lower one once it has kicked in. */
  public double activeLimitPerMotor() {
    boolean lowered =
        limits.hasSupplyLowerLimit() && secondsLimited >= limits.supplyLowerTimeSeconds();
    return lowered ? limits.supplyLowerAmpsPerMotor() : limits.supplyAmpsPerMotor();
  }

  private double supplyAmpsPerMotor(double volts, double backEmf, double batteryVolts) {
    double statorAmps = (volts - backEmf) / plant.windingResistanceOhms();
    return Math.abs(statorAmps * volts / batteryVolts) / motorCount;
  }

  private void track(boolean limited, double supplyAmpsPerMotor, double dtSeconds) {
    if (limited) {
      secondsLimited += dtSeconds;
    } else if (supplyAmpsPerMotor < limits.supplyLowerAmpsPerMotor()) {
      secondsLimited = NOT_LIMITED_SECONDS;
    }
  }
}
