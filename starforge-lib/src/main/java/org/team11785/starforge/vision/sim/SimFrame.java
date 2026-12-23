package org.team11785.starforge.vision.sim;

import org.team11785.starforge.vision.PoseObservation;

/** One picture a sim camera took, still on its way to the robot. */
record SimFrame(double takenAtSeconds, int[] tagIds, PoseObservation[] observations) {}
