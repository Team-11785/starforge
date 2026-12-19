package org.team11785.starforge.operator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.geometry.Pose2d;
import java.util.List;
import org.junit.jupiter.api.Test;

class TargetGridTest {
  private static final String EXPECTED_JSON =
      "{\"format\":1,\"name\":\"Test \\\"grid\\\"\",\"columns\":1,\"rows\":2,"
          + "\"mirroredForRed\":false,"
          + "\"pieces\":[{\"id\":\"Ball\",\"color\":\"#FF6400\"},{\"id\":\"Box\",\"color\":\"#0000FF\"}],"
          + "\"targets\":["
          + "{\"id\":\"Low\",\"column\":0,\"row\":0,\"group\":\"Only\",\"pieces\":[\"Ball\",\"Box\"],"
          + "\"x\":1.5,\"y\":2.0,\"headingDegrees\":180.0,\"state\":\"ScoreLow\"},"
          + "{\"id\":\"High\",\"column\":0,\"row\":1,\"group\":\"Only\",\"pieces\":[\"Box\"],"
          + "\"x\":1.5,\"y\":3.0,\"headingDegrees\":180.0,\"state\":\"ScoreHigh\"}]}";

  @Test
  void findsTargetsAndPiecesById() {
    TargetGrid grid = TestGrids.twoTargets();

    assertEquals(1, grid.indexOf(TestGrids.HIGH));
    assertEquals(TargetGrid.NOT_FOUND, grid.indexOf("Nowhere"));
    assertEquals(0, grid.pieceIndexOf(TestGrids.BALL));
    assertTrue(grid.target(0).allows(TestGrids.BOX));
    assertFalse(grid.target(1).allows(TestGrids.BALL));
  }

  @Test
  void writesTheAppJson() {
    assertEquals(EXPECTED_JSON, TargetGridJson.write(TestGrids.twoTargets()));
  }

  @Test
  void refusesATargetOutsideTheGrid() {
    TargetGridBuilder builder = new TargetGridBuilder("g", 1, 1).piece(new PieceType("p", 0));

    assertThrows(
        IllegalArgumentException.class,
        () -> builder.target("t", 1, 0, "g", List.of("p"), Pose2d.kZero, "s"));
  }

  @Test
  void refusesAnUnknownPiece() {
    TargetGridBuilder builder = new TargetGridBuilder("g", 1, 1);

    assertThrows(
        IllegalArgumentException.class,
        () -> builder.target("t", 0, 0, "g", List.of("p"), Pose2d.kZero, "s"));
  }

  @Test
  void refusesDuplicateIds() {
    TargetGridBuilder builder =
        new TargetGridBuilder("g", 2, 1)
            .piece(new PieceType("p", 0))
            .target("t", 0, 0, "g", List.of("p"), Pose2d.kZero, "s")
            .target("t", 1, 0, "g", List.of("p"), Pose2d.kZero, "s");

    assertThrows(IllegalArgumentException.class, builder::build);
  }
}
