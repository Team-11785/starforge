package org.team11785.starforge.vision;

import org.team11785.starforge.vision.io.VisionIO;
import org.team11785.starforge.vision.pipeline.VisionPipeline;

/**
 * One camera ready to build: where it is, how it is read, and how its poses are judged. Cameras may
 * share one pipeline or each have their own (for example a heading-only camera).
 */
public record CameraSetup(CameraConfig config, VisionIO io, VisionPipeline pipeline) {}
