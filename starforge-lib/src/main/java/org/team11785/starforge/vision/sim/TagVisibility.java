package org.team11785.starforge.vision.sim;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Translation3d;

/**
 * Whether a camera can see a tag: close enough, inside the field of view, and facing the camera. A
 * tag's front is its pose's +x axis, as in WPILib field layouts.
 */
public class TagVisibility {
  private final SimCameraSpec spec;

  public TagVisibility(SimCameraSpec spec) {
    this.spec = spec;
  }

  public boolean canSee(Pose3d cameraPose, Pose3d tagPose) {
    Translation3d tagInCamera = tagPose.relativeTo(cameraPose).getTranslation();
    return isInRange(tagInCamera) && isInView(tagInCamera) && isFacing(cameraPose, tagPose);
  }

  public double distanceMeters(Pose3d cameraPose, Pose3d tagPose) {
    return cameraPose.getTranslation().getDistance(tagPose.getTranslation());
  }

  private boolean isInRange(Translation3d tagInCamera) {
    return tagInCamera.getNorm() <= spec.maxDistanceMeters();
  }

  private boolean isInView(Translation3d tagInCamera) {
    double forward = tagInCamera.getX();
    return forward > 0.0
        && Math.abs(Math.atan2(tagInCamera.getY(), forward)) <= spec.horizontalFovRadians() / 2.0
        && Math.abs(Math.atan2(tagInCamera.getZ(), forward)) <= spec.verticalFovRadians() / 2.0;
  }

  private static boolean isFacing(Pose3d cameraPose, Pose3d tagPose) {
    Translation3d cameraInTag = cameraPose.relativeTo(tagPose).getTranslation();
    return cameraInTag.getX() > 0.0;
  }
}
