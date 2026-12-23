package org.team11785.starforge.swerve.io.phoenix;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.Pigeon3Configuration;
import com.ctre.phoenix6.hardware.Pigeon3;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.PhoenixRetry;
import org.team11785.starforge.hardware.phoenix.Pigeon3ConfigurationAttempt;
import org.team11785.starforge.swerve.io.GyroIO;
import org.team11785.starforge.swerve.io.GyroIOInputs;

/** The CTRE Pigeon 3, sampled together with the wheels by {@link PigeonYawReader}. */
public class GyroIOPigeon3 implements GyroIO {
  private static final String DEVICE_KIND = "Pigeon 3";

  private final PigeonYawReader yawReader;

  public GyroIOPigeon3(
      int canId, CANBus canBus, Pigeon3Configuration configuration, PhoenixContext phoenix) {
    Pigeon3 pigeon = new Pigeon3(canId, canBus);
    PhoenixRetry retry = PhoenixRetry.forDevice(DEVICE_KIND, canId, canBus.getName());
    retry.applyConfiguration(new Pigeon3ConfigurationAttempt(pigeon, configuration));
    pigeon.getConfigurator().setYaw(PigeonYawReader.BOOT_YAW_DEGREES);
    yawReader = new PigeonYawReader(pigeon, canBus.getName(), phoenix);
    pigeon.optimizeBusUtilization();
  }

  @Override
  public void updateInputs(GyroIOInputs inputs) {
    yawReader.updateInputs(inputs);
  }
}
