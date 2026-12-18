/**
 * The vision measurement chain: {@link VisionPipeline} (reject, weigh, restrict) and {@link
 * CameraProcessor}, which runs one camera's frames through it into a {@code VisionMeasurementSink}
 * and fills {@link CameraResults} for logging.
 */
package org.team11785.starforge.vision.pipeline;
