SAMPLE_JAVA = """package frc.robot;

public final class DriveConstants {
  public static final double DRIVE_KS = 0.1;
  public static final double DRIVE_KV = 0.12d;
  private static final double STEER_KP = 80.0;
  // public static final double OLD_KP = 3.0;
  static final double TRACK_WIDTH = Units.inchesToMeters(22.5);
  public static final double DUPLICATED = 1.0;

  private static final Slot0Configs steerGains =
      new Slot0Configs().withKP(100).withKI(0).withKD(0.5).withKS(0.1);
}
"""

OTHER_JAVA = """package frc.robot;

public final class Other {
  public static final double DUPLICATED = 2.0;
}
"""
