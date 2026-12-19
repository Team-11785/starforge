package org.team11785.starforge.operator.io;

/** One step of a scripted operator: at {@code atSeconds} choose this target and piece. */
public record ScriptedSelection(double atSeconds, String targetId, String pieceType) {}
