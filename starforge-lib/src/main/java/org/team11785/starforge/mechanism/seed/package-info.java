/**
 * Seed and check: a Talon FX keeps closing its 1 kHz loop on its own rotor sensor, and a
 * Systemcore-side absolute sensor (a duty-cycle encoder, a potentiometer, a limit switch) sets the
 * Talon's position at boot and again whenever the mechanism is still and the two disagree. A large
 * disagreement while moving means a belt or chain skipped and raises an alert. {@link
 * ExternalPositionSeed} is the default {@link PositionSeed} for any external encoder.
 */
package org.team11785.starforge.mechanism.seed;
