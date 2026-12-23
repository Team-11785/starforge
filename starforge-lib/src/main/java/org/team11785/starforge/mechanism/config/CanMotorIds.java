package org.team11785.starforge.mechanism.config;

/**
 * Where a mechanism's motors sit on CAN.
 *
 * @param busName the CAN bus name ("can_s0" to "can_s4" for Systemcore's ports, or a CANivore name)
 * @param leaderId the motor that runs the closed loop
 * @param followerId the motor that copies the leader, or {@link #NO_FOLLOWER}
 * @param followerOpposesLeader whether the follower spins against the leader
 */
public record CanMotorIds(
    String busName, int leaderId, int followerId, boolean followerOpposesLeader) {
  public static final int NO_FOLLOWER = -1;

  public static CanMotorIds single(String busName, int leaderId) {
    return new CanMotorIds(busName, leaderId, NO_FOLLOWER, false);
  }

  public boolean hasFollower() {
    return followerId != NO_FOLLOWER;
  }
}
