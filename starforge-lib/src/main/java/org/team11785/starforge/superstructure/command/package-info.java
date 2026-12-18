/**
 * Commands over the superstructure: {@link GoToState}, {@link GoThroughStates}, {@link
 * ScoreAtState} and {@link RehomeSuperstructure}. They only request states; the graph logic is in
 * {@code GraphFollower}, so moving to Commands v3 means rewriting only these.
 */
package org.team11785.starforge.superstructure.command;
