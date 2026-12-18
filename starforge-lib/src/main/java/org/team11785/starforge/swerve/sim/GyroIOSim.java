package org.team11785.starforge.swerve.sim;

import static edu.wpi.first.units.Units.RadiansPerSecond;

import org.ironmaple.simulation.drivesims.GyroSimulation;
import org.team11785.starforge.swerve.io.GyroIO;
import org.team11785.starforge.swerve.io.GyroIOInputs;

/** The maple-sim gyro: the physics body's heading, with modeled drift and noise. */
public class GyroIOSim implements GyroIO {
  private final GyroSimulation gyro;

  public GyroIOSim(GyroSimulation gyro) {
    this.gyro = gyro;
  }

  @Override
  public void updateInputs(GyroIOInputs inputs) {
    inputs.connected = true;
    inputs.yawPosition = gyro.getGyroReading();
    inputs.yawVelocityRadPerSec = gyro.getMeasuredAngularVelocity().in(RadiansPerSecond);
    inputs.odometryYawTimestamps = SimOdometryTimestamps.forLastLoop();
    inputs.odometryYawPositions = gyro.getCachedGyroReadings();
  }
}
