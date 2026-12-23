package org.ironmaple.simulation.motorsims;

import static org.wpilib.units.Units.Amps;
import static org.wpilib.units.Units.Volts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.wpilib.driverstation.DriverStationErrors;
import org.wpilib.math.filter.LinearFilter;
import org.wpilib.networktables.DoublePublisher;
import org.wpilib.networktables.NetworkTable;
import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.simulation.BatterySim;
import org.wpilib.simulation.SystemcoreSim;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Voltage;

/**
 * <h1>Simulates the main battery of the robot.</h1>
 *
 * <p>This class simulates the behavior of a robot's battery. Electrical appliances can be added to
 * the battery to draw current. The battery voltage is affected by the current drawn from various
 * appliances.
 */
public class SimulatedBattery {
  // A fully charged battery at rest, and what it loses per amp.
  private static final double FRESH_RESTING_VOLTS = 13.5;
  private static final double FRESH_RESISTANCE_OHMS = 0.02;

  private static double restingVolts = FRESH_RESTING_VOLTS;
  private static double resistanceOhms = FRESH_RESISTANCE_OHMS;

  // One robot loop of sub-ticks. Starforge change, was 50: a battery sags at once, and 0.2 s of
  // averaging hid a launch from the robot until it was over.
  private static final int SUB_TICKS_AVERAGED = 5;
  private static final LinearFilter currentFilter = LinearFilter.movingAverage(SUB_TICKS_AVERAGED);

  private static final List<Supplier<Current>> electricalAppliances = new ArrayList<>();

  // The current battery voltage in volts.
  private static double batteryVoltageVolts = FRESH_RESTING_VOLTS;

  // WPILib 2027 removed SmartDashboard; publish to the same NetworkTables topics it used.
  private static final NetworkTable batterySimTable =
      NetworkTableInstance.getDefault().getTable("SmartDashboard/BatterySim");
  private static final DoublePublisher totalCurrentPublisher =
      batterySimTable.getDoubleTopic("TotalCurrent (Amps)").publish();
  private static final DoublePublisher batteryVoltagePublisher =
      batterySimTable.getDoubleTopic("BatteryVoltage (Volts)").publish();

  /**
   * <h2>Swaps the battery.</h2>
   *
   * <p>Starforge addition: a worn battery rests lower and sags more per amp.
   *
   * @param newRestingVolts the voltage with nothing running
   * @param newResistanceOhms the volts lost per amp drawn
   */
  public static void swap(double newRestingVolts, double newResistanceOhms) {
    restingVolts = newRestingVolts;
    resistanceOhms = newResistanceOhms;
    batteryVoltageVolts = newRestingVolts;
  }

  /**
   * <h2>Adds a custom electrical appliance.</h2>
   *
   * <p>Connects the electrical appliance to the battery, allowing it to draw current from the
   * battery.
   *
   * @param customElectricalAppliances The supplier for the current drawn by the appliance.
   */
  public static void addElectricalAppliances(Supplier<Current> customElectricalAppliances) {
    electricalAppliances.add(customElectricalAppliances);
  }

  /**
   * <h2>Adds a motor to the list of electrical appliances.</h2>
   *
   * <p>The motor will draw current from the battery.
   *
   * @param mapleMotorSim The motor simulation object.
   */
  public static void addMotor(MapleMotorSim mapleMotorSim) {
    electricalAppliances.add(mapleMotorSim::getSupplyCurrent);
  }

  /**
   * <h2>Updates the battery simulation.</h2>
   *
   * <p>Calculates the battery voltage based on the current drawn by all appliances.
   *
   * <p>The battery voltage is clamped to avoid going below the brownout voltage.
   */
  public static void simulationSubTick() {
    double totalCurrentAmps = getTotalCurrentDrawn().in(Amps);
    totalCurrentAmps = currentFilter.calculate(totalCurrentAmps);

    batteryVoltageVolts =
        BatterySim.calculateLoadedBatteryVoltage(restingVolts, resistanceOhms, totalCurrentAmps);

    if (Double.isNaN(batteryVoltageVolts)) {
      batteryVoltageVolts = 12.0;
      DriverStationErrors.reportError(
          "[MapleSim] Internal Library Error: Calculated battery voltage is invalid"
              + ", reverting to normal operation voltage...",
          false);
    }
    if (batteryVoltageVolts < SystemcoreSim.getBrownoutVoltage()) {
      batteryVoltageVolts = SystemcoreSim.getBrownoutVoltage();
      DriverStationErrors.reportError(
          "[MapleSim] BrownOut Detected, protecting battery voltage...", false);
    }

    SystemcoreSim.setVInVoltage(batteryVoltageVolts);

    totalCurrentPublisher.set(totalCurrentAmps);
    batteryVoltagePublisher.set(batteryVoltageVolts);
  }

  /**
   * <h2>Obtains the voltage of the battery.</h2>
   *
   * @return The battery voltage as a {@link Voltage} object.
   */
  public static Voltage getBatteryVoltage() {
    return Volts.of(batteryVoltageVolts);
  }

  /**
   * <h2>Obtains the total current drawn from the battery.</h2>
   *
   * <p>Iterates through all the appliances to obtain the total current used.
   *
   * @return The total current as a {@link Current} object.
   */
  public static Current getTotalCurrentDrawn() {
    double totalCurrentAmps =
        electricalAppliances.stream()
            .mapToDouble(currentSupplier -> currentSupplier.get().in(Amps))
            .sum();
    return Amps.of(totalCurrentAmps);
  }

  /**
   * <h2>Clamps the voltage according to the supplied voltage and the battery's capabilities.</h2>
   *
   * <p>If the supplied voltage exceeds the battery's maximum voltage, it will be reduced to match
   * the battery's voltage.
   *
   * @param voltage The voltage to be clamped.
   * @return The clamped voltage as a {@link Voltage} object.
   */
  public static Voltage clamp(Voltage voltage) {
    return Volts.of(Math.clamp(voltage.in(Volts), -batteryVoltageVolts, batteryVoltageVolts));
  }
}
