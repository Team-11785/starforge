/**
 * Auto-align math, robot-free. {@link DriveToPoseController} drives to a pose with a {@link
 * DistanceProfile} and a {@link HeadingProfile}; {@link AlignAssistController} aims while the
 * driver drives. Strategies: {@link AlignGoal} (fixed, nearest, alliance-flipped), {@link
 * AlignConstraintsSource} (fixed, slow/fast switch), {@link HeadingTarget} and {@link
 * TranslationAssist} (driver, {@link LaneSnap}). Commands are in {@code align.command}.
 */
package org.team11785.starforge.swerve.align;
