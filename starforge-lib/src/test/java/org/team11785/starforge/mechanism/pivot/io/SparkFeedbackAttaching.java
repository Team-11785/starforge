package org.team11785.starforge.mechanism.pivot.io;

import org.junit.jupiter.api.function.Executable;
import org.team11785.starforge.mechanism.pivot.PivotEncoder;

/** Picks a Spark pivot's feedback, for assertThrows without a lambda. */
class SparkFeedbackAttaching implements Executable {
  private final PivotEncoder encoder;

  SparkFeedbackAttaching(PivotEncoder encoder) {
    this.encoder = encoder;
  }

  @Override
  public void execute() {
    PivotSparkFeedback.attach(new UnusedSparkConfigTarget(), encoder);
  }
}
