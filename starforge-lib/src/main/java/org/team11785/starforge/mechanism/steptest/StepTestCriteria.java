package org.team11785.starforge.mechanism.steptest;

/**
 * One scored step: hold the start value, step to the step value, grade the response. Values are in
 * the mechanism's units (m, rad or rad/s).
 *
 * @param startValue held first until the mechanism settles
 * @param stepValue the commanded step
 * @param tolerance how close counts as reached
 * @param maxSettleSeconds pass if it settles within this time
 * @param maxOvershoot and never goes further than this past the step value
 * @param holdSeconds time spent holding the start value
 * @param measureSeconds time spent measuring after the step
 */
public record StepTestCriteria(
    double startValue,
    double stepValue,
    double tolerance,
    double maxSettleSeconds,
    double maxOvershoot,
    double holdSeconds,
    double measureSeconds) {}
