package org.team11785.starforge.superstructure;

/** An edge as the builder was given it, before its states are turned into indices. */
record PendingEdge(SuperstructureState from, SuperstructureState to, EdgePlan plan) {}
