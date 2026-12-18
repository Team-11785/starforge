package org.team11785.starforge.hardware.phoenix;

/** What every Phoenix IO needs besides its own configuration. */
public record PhoenixContext(PhoenixSettings settings, PhoenixSignals signals) {}
