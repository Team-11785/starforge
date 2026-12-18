package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StateGraphTest {
  private static final int ELEVATOR = 0;
  private static final int PIVOT = 1;

  private final FakeSuperstructure rig = FakeSuperstructure.withoutHoming();
  private final StateGraph graph = rig.graph;

  @Test
  void directEdgeIsTheShortestPath() {
    assertEquals(index(rig.score), graph.nextHop(index(rig.stow), index(rig.score)));
    assertEquals(1, graph.distance(index(rig.stow), index(rig.score)));
    assertEquals("Stow>Score", graph.pathText(index(rig.stow), index(rig.score)));
  }

  @Test
  void pathGoesThroughTheHub() {
    assertEquals(index(rig.stow), graph.nextHop(index(rig.intake), index(rig.high)));
    assertEquals("Intake>Stow>High", graph.pathText(index(rig.intake), index(rig.high)));
  }

  @Test
  void oneWayEdgesAreNotTakenBackwards() {
    assertEquals("Score>Intake>Stow", graph.pathText(index(rig.score), index(rig.stow)));
    assertNull(graph.edge(index(rig.score), index(rig.stow)));
  }

  @Test
  void aStateWithNoEdgesIsUnreachable() {
    assertEquals(StateGraph.UNREACHABLE, graph.nextHop(index(rig.stow), index(rig.island)));
    assertEquals(StateGraph.UNREACHABLE, graph.distance(index(rig.island), index(rig.stow)));
    assertEquals("", graph.pathText(index(rig.stow), index(rig.island)));
  }

  @Test
  void pathToItselfIsJustThatState() {
    assertEquals(index(rig.high), graph.nextHop(index(rig.high), index(rig.high)));
    assertEquals(0, graph.distance(index(rig.high), index(rig.high)));
    assertEquals("High", graph.pathText(index(rig.high), index(rig.high)));
  }

  @Test
  void sequencedEdgeMovesTheElevatorFirst() {
    Edge edge = graph.edge(index(rig.stow), index(rig.score));
    assertEquals(2, edge.stepCount());
    assertArrayEquals(new int[] {ELEVATOR}, edge.step(0));
    assertArrayEquals(new int[] {PIVOT}, edge.step(1));
    assertEquals("Stow->Score", edge.name());
  }

  @Test
  void twoWayEdgeReversesTheStepsOnTheWayBack() {
    FakeJoint elevator = new FakeJoint("E", 0.0, 1.0, 1.0);
    FakeJoint pivot = new FakeJoint("P", 0.0, 1.0, 1.0);
    SuperstructureState low = new SuperstructureState("Low", 0.0, 0.0);
    SuperstructureState up = new SuperstructureState("Up", 1.0, 1.0);
    StateGraph twoWay =
        new StateGraphBuilder(elevator, pivot)
            .state(low)
            .state(up)
            .twoWay(low, up, EdgePlan.first(elevator).then(pivot))
            .build();

    assertArrayEquals(new int[] {PIVOT}, twoWay.edge(1, 0).step(0));
    assertArrayEquals(new int[] {ELEVATOR}, twoWay.edge(1, 0).step(1));
  }

  @Test
  void textListsEveryStateAndEdge() {
    String text = graph.text();
    assertTrue(text.startsWith("flowchart LR"));
    assertTrue(text.contains("  Island\n"));
    assertTrue(text.contains("  Stow --> Score\n"));
    assertFalse(text.contains("Score --> Stow"));
  }

  @Test
  void rejectsAStateWithTheWrongNumberOfGoals() {
    StateGraphBuilder builder = new StateGraphBuilder(rig.elevator, rig.pivot);
    SuperstructureState oneGoal = new SuperstructureState("OneGoal", 0.0);
    assertThrows(IllegalArgumentException.class, new StateAdding(builder, oneGoal));
  }

  @Test
  void rejectsTwoStatesWithTheSameName() {
    StateGraphBuilder builder = new StateGraphBuilder(rig.elevator, rig.pivot).state(rig.stow);
    SuperstructureState twin = new SuperstructureState("Stow", 1.0, 1.0);
    assertThrows(IllegalArgumentException.class, new StateAdding(builder, twin));
  }

  @Test
  void rejectsAnEdgeToAStateNotAdded() {
    StateGraphBuilder builder =
        new StateGraphBuilder(rig.elevator, rig.pivot)
            .state(rig.stow)
            .edge(rig.stow, rig.high, EdgePlan.parallel());
    assertThrows(IllegalArgumentException.class, new GraphBuilding(builder));
  }

  @Test
  void rejectsAJointInTwoSteps() {
    StateGraphBuilder builder =
        new StateGraphBuilder(rig.elevator, rig.pivot)
            .state(rig.stow)
            .state(rig.high)
            .edge(rig.stow, rig.high, EdgePlan.first(rig.elevator).then(rig.elevator));
    assertThrows(IllegalArgumentException.class, new GraphBuilding(builder));
  }

  @Test
  void requestingAStateOutsideTheGraphFails() {
    SuperstructureState stranger = new SuperstructureState("Stranger", 0.0, 0.0);
    assertThrows(IllegalArgumentException.class, new StateLookup(graph, stranger));
  }

  private int index(SuperstructureState state) {
    return graph.indexOf(state);
  }
}
