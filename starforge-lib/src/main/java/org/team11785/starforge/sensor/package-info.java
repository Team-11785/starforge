/**
 * Sensors wired to the Systemcore or on CAN that are not a motor's own encoder: distance sensors,
 * absolute and relative encoders and limit switches, each behind an IO strategy with Real, Sim and
 * None implementations and AdvantageKit inputs. A {@link SensorRefreshGroup} reads every registered
 * sensor once at the top of the loop, the way {@code PhoenixSignals.refreshAll()} does for CAN.
 */
package org.team11785.starforge.sensor;
