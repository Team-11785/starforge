package org.team11785.starforge.feedback.led.status;

import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StringArraySubscriber;
import org.team11785.starforge.diagnostics.MicrosecondClock;

/**
 * Counts every WPILib {@code Alert} in one group (the default group is "Alerts") from the arrays
 * WPILib publishes under {@code /SmartDashboard/<group>/errors} and {@code warnings}. Reading an NT
 * string array allocates, so the counts are re-read at most every half second, on the injected
 * clock. NetworkTables is not replayed: wrap it in {@link LoggedAlertCounts}.
 */
public class NetworkTablesAlertCounts implements AlertCounts {
  public static final String DEFAULT_GROUP = "Alerts";

  private static final long REREAD_MICROSECONDS = 500_000;
  private static final String[] NONE = new String[0];

  private final StringArraySubscriber errors;
  private final StringArraySubscriber warnings;
  private final MicrosecondClock clock;
  private long lastReadMicroseconds = Long.MIN_VALUE;
  private int errorCount;
  private int warningCount;

  public NetworkTablesAlertCounts(String group, MicrosecondClock clock) {
    NetworkTable table = NetworkTableInstance.getDefault().getTable("SmartDashboard");
    NetworkTable groupTable = table.getSubTable(group);
    errors = groupTable.getStringArrayTopic("errors").subscribe(NONE);
    warnings = groupTable.getStringArrayTopic("warnings").subscribe(NONE);
    this.clock = clock;
  }

  @Override
  public int activeErrors() {
    rereadWhenStale();
    return errorCount;
  }

  @Override
  public int activeWarnings() {
    rereadWhenStale();
    return warningCount;
  }

  private void rereadWhenStale() {
    long now = clock.nowMicroseconds();
    if (now - lastReadMicroseconds < REREAD_MICROSECONDS) {
      return;
    }
    lastReadMicroseconds = now;
    errorCount = errors.get().length;
    warningCount = warnings.get().length;
  }
}
