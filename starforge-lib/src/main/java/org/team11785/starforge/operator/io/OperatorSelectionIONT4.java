package org.team11785.starforge.operator.io;

import edu.wpi.first.networktables.IntegerSubscriber;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StringSubscriber;
import org.team11785.starforge.diagnostics.MicrosecondClock;

/**
 * The operator app's selection over NetworkTables 4: the app publishes {@link
 * OperatorTopics#SELECTION} ({@link SelectionMessage}) and counts up {@link
 * OperatorTopics#HEARTBEAT}. The string is read only when it changed, so a quiet loop allocates
 * nothing. The heartbeat is timed on the injected clock ({@code FpgaClock} on the robot); the
 * result is logged, so replay does not need the clock.
 */
public class OperatorSelectionIONT4 implements OperatorSelectionIO {
  public static final double DEFAULT_HEARTBEAT_TIMEOUT_SECONDS = 0.5;

  private static final String NO_SELECTION = "";
  private static final long NO_BEAT = -1;

  private final StringSubscriber selection;
  private final IntegerSubscriber heartbeat;
  private final HeartbeatWatch heartbeatWatch;
  private final MicrosecondClock clock;
  private long lastSelectionChange = 0;

  public OperatorSelectionIONT4(MicrosecondClock clock) {
    this(NetworkTableInstance.getDefault(), clock, DEFAULT_HEARTBEAT_TIMEOUT_SECONDS);
  }

  public OperatorSelectionIONT4(
      NetworkTableInstance networkTables, MicrosecondClock clock, double heartbeatTimeoutSeconds) {
    selection = networkTables.getStringTopic(OperatorTopics.SELECTION).subscribe(NO_SELECTION);
    heartbeat = networkTables.getIntegerTopic(OperatorTopics.HEARTBEAT).subscribe(NO_BEAT);
    heartbeatWatch = new HeartbeatWatch(heartbeatTimeoutSeconds);
    this.clock = clock;
  }

  @Override
  public void updateInputs(OperatorSelectionIOInputs inputs) {
    readSelectionWhenChanged(inputs);
    inputs.connected = heartbeatWatch.isAlive(heartbeat.get(), clock.nowMicroseconds());
  }

  private void readSelectionWhenChanged(OperatorSelectionIOInputs inputs) {
    long change = selection.getLastChange();
    if (change == lastSelectionChange) {
      return;
    }
    lastSelectionChange = change;
    SelectionMessage.readInto(selection.get(), inputs);
  }
}
