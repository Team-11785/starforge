package org.team11785.starforge.superstructure;

import java.util.List;

/** What a robot run leaves in its log: the logged outputs and the joints' positions (inputs). */
record RecordedRun(List<String> outputs, double[] elevatorPositions, double[] dispenserPositions) {}
