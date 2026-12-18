/**
 * Ready-made commands for the generic mechanisms: {@link MoveToHeight}, {@link MoveToAngle}, {@link
 * RunRollerUntilPiece}, {@link RunRollerAtVolts}, {@link EjectUntilClear}, {@link SpinUpFlywheel},
 * {@link HomeToHardStop} and {@link UseMotionConstraints}. Each requires its subsystem (except
 * {@code UseMotionConstraints}, which must not interrupt a move) and finishes when the subsystem
 * reports it is done.
 */
package org.team11785.starforge.mechanism.command;
