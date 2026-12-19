package org.team11785.starforge.operator.io;

/** A source of operator selections. The default reads nothing, which is what replay needs. */
public interface OperatorSelectionIO {
  default void updateInputs(OperatorSelectionIOInputs inputs) {}
}
