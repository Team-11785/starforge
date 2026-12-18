package org.team11785.starforge.swerve;

import edu.wpi.first.math.kinematics.SwerveDriveKinematics;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import org.team11785.starforge.heading.EncoderHeading;
import org.team11785.starforge.heading.HeadingChain;
import org.team11785.starforge.heading.HeadingSource;
import org.team11785.starforge.swerve.heading.GyroHeading;
import org.team11785.starforge.swerve.io.ModuleIO;
import org.team11785.starforge.swerve.odometry.SwerveOdometry;

/**
 * Builds a {@link Drive} from its IO objects. Heading comes from the first connected gyro, and from
 * the wheel encoders when none are. The graph is the same for real, sim and replay; only the IO
 * objects passed in differ, which is what keeps replay faithful.
 */
public final class SwerveDriveFactory {
  private SwerveDriveFactory() {}

  /**
   * @param moduleIOs in {@link ModuleCorner} order
   * @param gyrosByPriority most trusted first; an empty list uses the wheel encoders alone
   * @param odometryLock the lock the odometry thread writes samples under
   */
  public static Drive create(
      ModuleIO[] moduleIOs,
      List<NamedGyro> gyrosByPriority,
      DriveConfig config,
      Lock odometryLock) {
    SwerveDriveKinematics kinematics = new SwerveDriveKinematics(config.moduleTranslations());
    Module[] modules = createModules(moduleIOs, config);
    HeadingSource headingSource = createHeadingSource(gyrosByPriority);
    SwerveOdometry odometry = new SwerveOdometry(kinematics, headingSource);
    return new Drive(modules, headingSource, odometry, kinematics, config, odometryLock);
  }

  private static Module[] createModules(ModuleIO[] moduleIOs, DriveConfig config) {
    Module[] modules = new Module[moduleIOs.length];
    for (int i = 0; i < moduleIOs.length; i++) {
      modules[i] = new Module(moduleIOs[i], i, config.wheelRadiusMeters());
    }
    return modules;
  }

  private static HeadingSource createHeadingSource(List<NamedGyro> gyrosByPriority) {
    List<HeadingSource> headings = new ArrayList<>(gyrosByPriority.size());
    for (NamedGyro gyro : gyrosByPriority) {
      headings.add(new GyroHeading(gyro.io(), gyro.name()));
    }
    return HeadingChain.of(headings, new EncoderHeading());
  }
}
