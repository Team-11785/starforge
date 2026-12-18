/**
 * Generic mechanisms: elevator, pivot, roller and flywheel. Each has a subsystem class, a config
 * record and an {@code io} subpackage with Talon FX, Sim and None implementations. Shared records
 * live in {@code config}, feedforward math in {@code model}, the simulated motor controller in
 * {@code sim}, ready-made commands in {@code command} and the scored step test in {@code steptest}.
 * Units are SI at the mechanism: meters, radians and radians per second.
 */
package org.team11785.starforge.mechanism;
