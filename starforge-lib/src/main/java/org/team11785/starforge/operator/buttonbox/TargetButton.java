package org.team11785.starforge.operator.buttonbox;

/** Pressing this button (1-based, as the Driver Station numbers them) selects the target. */
public record TargetButton(int button, String targetId) {}
