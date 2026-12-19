package org.team11785.starforge.operator;

import edu.wpi.first.math.geometry.Pose2d;
import java.util.List;
import java.util.Locale;

/**
 * Writes a {@link TargetGrid} as the JSON the operator app reads (format {@value #FORMAT}, page 26
 * of the Book). Call it once at startup and keep the text: it allocates.
 */
public final class TargetGridJson {
  /** Bumped when the app must change to read the JSON. */
  public static final int FORMAT = 1;

  private static final String COLOR_FORMAT = "#%06X";

  private TargetGridJson() {}

  public static String write(TargetGrid grid) {
    StringBuilder json = new StringBuilder();
    json.append("{\"format\":").append(FORMAT);
    appendField(json, "name", grid.name());
    json.append(",\"columns\":").append(grid.columns());
    json.append(",\"rows\":").append(grid.rows());
    json.append(",\"mirroredForRed\":").append(grid.mirroredForRed());
    json.append(",\"pieces\":[");
    appendPieces(json, grid.pieces());
    json.append("],\"targets\":[");
    appendTargets(json, grid.targets());
    return json.append("]}").toString();
  }

  private static void appendPieces(StringBuilder json, List<PieceType> pieces) {
    for (int index = 0; index < pieces.size(); index++) {
      appendSeparator(json, index);
      PieceType piece = pieces.get(index);
      json.append("{\"id\":");
      JsonText.appendString(json, piece.id());
      appendField(json, "color", String.format(Locale.ROOT, COLOR_FORMAT, piece.rgbColor()));
      json.append('}');
    }
  }

  private static void appendTargets(StringBuilder json, List<OperatorTarget> targets) {
    for (int index = 0; index < targets.size(); index++) {
      appendSeparator(json, index);
      appendTarget(json, targets.get(index));
    }
  }

  private static void appendTarget(StringBuilder json, OperatorTarget target) {
    json.append("{\"id\":");
    JsonText.appendString(json, target.id());
    json.append(",\"column\":").append(target.column());
    json.append(",\"row\":").append(target.row());
    appendField(json, "group", target.group());
    json.append(",\"pieces\":[");
    appendStrings(json, target.allowedPieces());
    json.append(']');
    appendPose(json, target.bluePose());
    appendField(json, "state", target.stateName());
    json.append('}');
  }

  private static void appendPose(StringBuilder json, Pose2d pose) {
    json.append(",\"x\":");
    JsonText.appendNumber(json, pose.getX());
    json.append(",\"y\":");
    JsonText.appendNumber(json, pose.getY());
    json.append(",\"headingDegrees\":");
    JsonText.appendNumber(json, pose.getRotation().getDegrees());
  }

  private static void appendStrings(StringBuilder json, List<String> texts) {
    for (int index = 0; index < texts.size(); index++) {
      appendSeparator(json, index);
      JsonText.appendString(json, texts.get(index));
    }
  }

  private static void appendField(StringBuilder json, String name, String value) {
    json.append(",\"").append(name).append("\":");
    JsonText.appendString(json, value);
  }

  private static void appendSeparator(StringBuilder json, int index) {
    if (index > 0) {
      json.append(',');
    }
  }
}
