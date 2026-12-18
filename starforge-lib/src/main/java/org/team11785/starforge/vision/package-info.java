/**
 * AprilTag vision for any robot. {@link Vision} is the subsystem, built by {@link VisionFactory}
 * from {@link CameraSetup}s; each {@link VisionCamera} runs its frames through {@link
 * LatencyCompensation} and a {@code VisionPipeline} into a {@link VisionMeasurementSink}. Shared
 * data: {@link PoseObservation}, {@link TargetObservation}, {@link CameraConfig}. Cameras live in
 * {@code limelight}, {@code photon} and {@code sim}; rules in {@code reject} and {@code trust}.
 */
package org.team11785.starforge.vision;
