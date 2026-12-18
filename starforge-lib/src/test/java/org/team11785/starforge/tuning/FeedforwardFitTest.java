package org.team11785.starforge.tuning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class FeedforwardFitTest {
  private static final double EPSILON = 1e-9;

  @Test
  void recoversAnExactLine() {
    List<Double> velocities = List.of(0.0, 1.0, 2.0, 3.0);
    List<Double> voltages = List.of(0.2, 0.32, 0.44, 0.56);

    FeedforwardGains gains = FeedforwardFit.fit(velocities, voltages);

    assertEquals(0.2, gains.kS(), EPSILON);
    assertEquals(0.12, gains.kV(), EPSILON);
  }
}
