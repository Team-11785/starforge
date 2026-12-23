package org.team11785.starforge.swerve.io.phoenix;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.Pigeon2Configuration;
import com.ctre.phoenix6.hardware.Pigeon2;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.PhoenixRetry;
import org.team11785.starforge.hardware.phoenix.Pigeon2ConfigurationAttempt;
import org.team11785.starforge.swerve.io.GyroIO;
import org.team11785.starforge.swerve.io.GyroIOInputs;

/** The CTRE Pigeon 2, sampled together with the wheels by {@link PigeonYawReader}. */
public class GyroIOPigeon2 implements GyroIO {
  private static final String DEVICE_KIND = "Pigeon 2";

  private final PigeonYawReader yawReader;

  public GyroIOPigeon2(
      int canId, CANBus canBus, Pigeon2Configuration configuration, PhoenixContext phoenix) {
    Pigeon2 pigeon = new Pigeon2(canId, canBus);
    PhoenixRetry retry = PhoenixRetry.forDevice(DEVICE_KIND, canId, canBus.getName());
    retry.applyConfiguration(new Pigeon2ConfigurationAttempt(pigeon, configuration));
    pigeon.getConfigurator().setYaw(PigeonYawReader.BOOT_YAW_DEGREES);
    yawReader = new PigeonYawReader(pigeon, canBus.getName(), phoenix);
    pigeon.optimizeBusUtilization();
  }

  @Override
  public void updateInputs(GyroIOInputs inputs) {
    yawReader.updateInputs(inputs);
  }
}
