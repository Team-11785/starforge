package org.team11785.starforge.superstructure;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The order joints move in along one edge. Each step moves its joints together and finishes when
 * all of them are at their goals; steps run one after another. Joints no step names move together
 * in a last step, so {@link #parallel()} moves everything at once and {@code
 * EdgePlan.first(pivot).then(elevator)} moves the pivot, then the elevator, then the rest.
 */
public final class EdgePlan {
  private static final EdgePlan PARALLEL = new EdgePlan(List.of());

  private final List<SuperstructureJoint[]> steps;

  private EdgePlan(List<SuperstructureJoint[]> steps) {
    this.steps = steps;
  }

  public static EdgePlan parallel() {
    return PARALLEL;
  }

  public static EdgePlan first(SuperstructureJoint... together) {
    return PARALLEL.then(together);
  }

  public EdgePlan then(SuperstructureJoint... together) {
    List<SuperstructureJoint[]> longer = new ArrayList<>(steps);
    longer.add(together.clone());
    return new EdgePlan(List.copyOf(longer));
  }

  /** The same steps in the opposite order, for the way back; unnamed joints still move last. */
  public EdgePlan reversed() {
    List<SuperstructureJoint[]> backwards = new ArrayList<>(steps);
    Collections.reverse(backwards);
    return new EdgePlan(List.copyOf(backwards));
  }

  /** Joint indices per step, with the unnamed joints as a last step. */
  int[][] resolve(SuperstructureJoint[] joints) {
    boolean[] named = new boolean[joints.length];
    List<int[]> resolved = new ArrayList<>();
    for (SuperstructureJoint[] step : steps) {
      resolved.add(indicesOf(step, joints, named));
    }
    int[] rest = unnamed(named);
    if (rest.length > 0) {
      resolved.add(rest);
    }
    return resolved.toArray(new int[0][]);
  }

  private static int[] indicesOf(
      SuperstructureJoint[] step, SuperstructureJoint[] joints, boolean[] named) {
    int[] indices = new int[step.length];
    for (int i = 0; i < step.length; i++) {
      indices[i] = indexOf(step[i], joints);
      if (named[indices[i]]) {
        throw new IllegalArgumentException(step[i].name() + " is in more than one step");
      }
      named[indices[i]] = true;
    }
    return indices;
  }

  private static int indexOf(SuperstructureJoint joint, SuperstructureJoint[] joints) {
    for (int i = 0; i < joints.length; i++) {
      if (joints[i] == joint) {
        return i;
      }
    }
    throw new IllegalArgumentException(joint.name() + " is not one of the graph's joints");
  }

  private static int[] unnamed(boolean[] named) {
    int[] rest = new int[named.length];
    int count = 0;
    for (int i = 0; i < named.length; i++) {
      if (!named[i]) {
        rest[count++] = i;
      }
    }
    return Arrays.copyOf(rest, count);
  }
}
