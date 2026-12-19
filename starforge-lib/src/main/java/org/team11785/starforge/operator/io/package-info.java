/**
 * Where the operator's selection comes from: the app over NetworkTables 4 ({@link
 * OperatorSelectionIONT4}), a script in sim ({@link OperatorSelectionIOSim}), or nothing in replay
 * ({@link OperatorSelectionIONone}). Every source fills the same {@code @AutoLog} inputs, so replay
 * reproduces the selection.
 */
package org.team11785.starforge.operator.io;
