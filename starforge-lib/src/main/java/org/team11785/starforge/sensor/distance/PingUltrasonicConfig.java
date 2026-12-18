package org.team11785.starforge.sensor.distance;

/**
 * A ping ultrasonic sensor (HC-SR04 style) on two roboRIO DIOs.
 *
 * @param pingChannel the DIO that triggers a ping
 * @param echoChannel the DIO the echo pulse comes back on
 * @param range the distances it reads reliably
 * @param staleLoops how many loops without a valid echo before it counts as disconnected
 */
public record PingUltrasonicConfig(
    int pingChannel, int echoChannel, DistanceRange range, int staleLoops) {}
