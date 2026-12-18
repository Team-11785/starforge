/**
 * AdvantageScope component poses in a CAD model's order. A robot model's {@code config.json} lists
 * its moving components in a fixed order; {@link ComponentPoseLayout} fills a {@code Pose3d[N]} in
 * that order from {@link ComponentPoseSource}s (a mount such as a carriage or pivot, an elevator
 * stage, or a fixed pose), and {@link ComponentPoseLogger} logs it every loop without allocating.
 */
package org.team11785.starforge.mechanism.visualization;
