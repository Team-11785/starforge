package org.team11785.starforge.feedback.led.status;

import org.team11785.starforge.sensor.InputsLog;

/** {@link BatteryInputsTape} for alert counts. */
final class AlertInputsTape implements InputsLog {
  private final AlertCountInputs inputs;
  private final int[] errors;
  private final int[] warnings;
  private final boolean replaying;
  private int loop = 0;

  private AlertInputsTape(
      AlertCountInputs inputs, int[] errors, int[] warnings, boolean replaying) {
    this.inputs = inputs;
    this.errors = errors;
    this.warnings = warnings;
    this.replaying = replaying;
  }

  static AlertInputsTape recording(AlertCountInputs inputs, int loops) {
    return new AlertInputsTape(inputs, new int[loops], new int[loops], false);
  }

  AlertInputsTape replayInto(AlertCountInputs replayInputs) {
    return new AlertInputsTape(replayInputs, errors.clone(), warnings.clone(), true);
  }

  @Override
  public void process() {
    if (replaying) {
      inputs.errors = errors[loop];
      inputs.warnings = warnings[loop];
    } else {
      errors[loop] = inputs.errors;
      warnings[loop] = inputs.warnings;
    }
    loop++;
  }
}
