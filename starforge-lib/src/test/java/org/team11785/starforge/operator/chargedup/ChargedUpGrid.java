package org.team11785.starforge.operator.chargedup;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.apriltag.AprilTagFields;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.util.Units;
import java.util.List;
import org.team11785.starforge.feedback.led.pattern.RgbColor;
import org.team11785.starforge.operator.PieceType;
import org.team11785.starforge.operator.TargetGrid;
import org.team11785.starforge.operator.TargetGridBuilder;

/**
 * The 2023 Charged Up grids as an example {@link TargetGrid}: nine columns of three rows on each
 * alliance, cones on the outer columns of each three-column grid, cubes in the middle, either in
 * the bottom (hybrid) row. Node positions come from WPILib's 2023 AprilTag layout: blue tags 6, 7
 * and 8 face out from the middle (cube) column of the left, co-op and right grids, and the cone
 * columns are 22 in to either side. Columns are numbered from the blue drivers' left (largest y).
 * Test data, not robot API: a 2023 robot would copy this into its own code.
 */
public final class ChargedUpGrid {
  public static final String CONE = "Cone";
  public static final String CUBE = "Cube";
  public static final String HYBRID_STATE = "Hybrid";
  public static final String CONE_MID_STATE = "ConeMid";
  public static final String CONE_HIGH_STATE = "ConeHigh";
  public static final String CUBE_MID_STATE = "CubeMid";
  public static final String CUBE_HIGH_STATE = "CubeHigh";
  public static final int COLUMNS = 9;
  public static final int ROWS = 3;
  public static final int HYBRID_ROW = 0;
  public static final int MID_ROW = 1;
  public static final int HIGH_ROW = 2;
  public static final List<Integer> BLUE_GRID_TAGS = List.of(6, 7, 8);
  public static final List<String> GROUPS = List.of("Left", "Coop", "Right");
  public static final double COLUMN_SPACING_METERS = Units.inchesToMeters(22.0);

  /**
   * From the tag face to the grid's outer edge, where the bumpers touch: 54.25 in from the alliance
   * wall to the edge minus the tags' 40.45 in *(inferred from the 2023 field drawings)*.
   */
  public static final double TAG_TO_GRID_EDGE_METERS = Units.inchesToMeters(54.25 - 40.45);

  /** Half the example robot's length with bumpers. A real robot uses its own. */
  public static final double HALF_ROBOT_LENGTH_METERS = 0.45;

  private static final int COLUMNS_PER_GRID = 3;
  private static final int CUBE_COLUMN_IN_GRID = 1;
  private static final List<String> ROW_NAMES = List.of("Hybrid", "Mid", "High");

  private ChargedUpGrid() {}

  public static AprilTagFieldLayout fieldLayout() {
    return AprilTagFieldLayout.loadField(AprilTagFields.k2023ChargedUp);
  }

  public static TargetGrid build() {
    return build(fieldLayout());
  }

  public static TargetGrid build(AprilTagFieldLayout layout) {
    TargetGridBuilder builder =
        new TargetGridBuilder("ChargedUp2023", COLUMNS, ROWS)
            .mirroredForRed()
            .piece(new PieceType(CONE, RgbColor.YELLOW))
            .piece(new PieceType(CUBE, RgbColor.PURPLE));
    for (int column = 0; column < COLUMNS; column++) {
      addColumn(builder, column, scoringPose(layout, column));
    }
    return builder.build();
  }

  public static String targetId(int column, int row) {
    return "C" + (column + 1) + "-" + ROW_NAMES.get(row);
  }

  public static boolean isCubeColumn(int column) {
    return column % COLUMNS_PER_GRID == CUBE_COLUMN_IN_GRID;
  }

  private static void addColumn(TargetGridBuilder builder, int column, Pose2d pose) {
    String group = GROUPS.get(column / COLUMNS_PER_GRID);
    builder.target(
        targetId(column, HYBRID_ROW),
        column,
        HYBRID_ROW,
        group,
        List.of(CONE, CUBE),
        pose,
        HYBRID_STATE);
    String piece = isCubeColumn(column) ? CUBE : CONE;
    builder.target(
        targetId(column, MID_ROW),
        column,
        MID_ROW,
        group,
        List.of(piece),
        pose,
        isCubeColumn(column) ? CUBE_MID_STATE : CONE_MID_STATE);
    builder.target(
        targetId(column, HIGH_ROW),
        column,
        HIGH_ROW,
        group,
        List.of(piece),
        pose,
        isCubeColumn(column) ? CUBE_HIGH_STATE : CONE_HIGH_STATE);
  }

  private static Pose2d scoringPose(AprilTagFieldLayout layout, int column) {
    int tagId = BLUE_GRID_TAGS.get(column / COLUMNS_PER_GRID);
    Pose2d tag = layout.getTagPose(tagId).orElseThrow().toPose2d();
    double offsetFromCube =
        (CUBE_COLUMN_IN_GRID - column % COLUMNS_PER_GRID) * COLUMN_SPACING_METERS;
    double x = tag.getX() + TAG_TO_GRID_EDGE_METERS + HALF_ROBOT_LENGTH_METERS;
    return new Pose2d(x, tag.getY() + offsetFromCube, Rotation2d.kPi);
  }
}
