package org.team11785.starforge.operator.chargedup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.math.geometry.Pose2d;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.operator.OperatorTarget;
import org.team11785.starforge.operator.TargetGrid;
import org.team11785.starforge.operator.TargetGridJson;

class ChargedUpGridTest {
  private static final double EPSILON = 1e-6;
  private static final int TARGETS = 27;
  private static final int CUBE_TAG = 7;
  private static final int MIDDLE_COLUMN = 4;
  private static final String GOLDEN_JSON = "charged-up-grid.json";

  private final AprilTagFieldLayout layout = ChargedUpGrid.fieldLayout();
  private final TargetGrid grid = ChargedUpGrid.build(layout);

  @Test
  void hasNineColumnsOfThreeRows() {
    assertEquals(TARGETS, grid.targetCount());
    assertEquals(ChargedUpGrid.COLUMNS, grid.columns());
    assertTrue(grid.mirroredForRed());
  }

  @Test
  void cubesInTheMiddleOfEachGridConesOutsideAndBothInTheHybridRow() {
    assertTrue(target(1, ChargedUpGrid.HIGH_ROW).allows(ChargedUpGrid.CUBE));
    assertFalse(target(1, ChargedUpGrid.HIGH_ROW).allows(ChargedUpGrid.CONE));
    assertTrue(target(0, ChargedUpGrid.MID_ROW).allows(ChargedUpGrid.CONE));
    assertFalse(target(8, ChargedUpGrid.MID_ROW).allows(ChargedUpGrid.CUBE));
    assertTrue(target(5, ChargedUpGrid.HYBRID_ROW).allows(ChargedUpGrid.CONE));
    assertTrue(target(5, ChargedUpGrid.HYBRID_ROW).allows(ChargedUpGrid.CUBE));
    assertEquals(ChargedUpGrid.CONE_HIGH_STATE, target(6, ChargedUpGrid.HIGH_ROW).stateName());
  }

  @Test
  void theCoopCubeColumnLinesUpWithItsTag() {
    Pose2d tag = layout.getTagPose(CUBE_TAG).orElseThrow().toPose2d();
    Pose2d node = target(MIDDLE_COLUMN, ChargedUpGrid.HIGH_ROW).bluePose();

    assertEquals(tag.getY(), node.getY(), EPSILON);
    assertEquals(180.0, node.getRotation().getDegrees(), EPSILON);
    assertTrue(node.getX() > tag.getX());
  }

  @Test
  void columnsStepTwentyTwoInchesFromTheDriversLeft() {
    for (int column = 1; column < ChargedUpGrid.COLUMNS; column++) {
      double step =
          target(column - 1, ChargedUpGrid.HIGH_ROW).bluePose().getY()
              - target(column, ChargedUpGrid.HIGH_ROW).bluePose().getY();
      assertEquals(ChargedUpGrid.COLUMN_SPACING_METERS, step, EPSILON);
    }
  }

  /**
   * The checked-in JSON is what the app's tests read and what page 26 shows. If this fails after a
   * deliberate change, rewrite the file from {@code TargetGridJson.write(ChargedUpGrid.build())}
   * and copy it to the app.
   */
  @Test
  void jsonMatchesTheCheckedInExample() throws IOException {
    ObjectMapper mapper = new ObjectMapper();
    try (InputStream golden = getClass().getResourceAsStream(GOLDEN_JSON)) {
      assertEquals(mapper.readTree(golden), mapper.readTree(TargetGridJson.write(grid)));
    }
  }

  @Test
  void jsonNamesEveryTarget() {
    String json = TargetGridJson.write(grid);

    assertTrue(json.contains("\"id\":\"C9-High\""));
    assertTrue(json.contains("\"mirroredForRed\":true"));
    assertTrue(json.contains("\"color\":\"#FFC800\""));
  }

  private OperatorTarget target(int column, int row) {
    return grid.target(grid.indexOf(ChargedUpGrid.targetId(column, row)));
  }
}
