package org.team11785.starforge.operator.io;

/**
 * Reads the app's selection message, {@code sequence|targetId|pieceType}, into the inputs. One
 * string topic keeps the three parts together: separate topics could arrive in different loops. A
 * malformed message changes nothing.
 */
public final class SelectionMessage {
  public static final char SEPARATOR = '|';

  private static final int NOT_FOUND = -1;

  private SelectionMessage() {}

  /** Returns false and leaves the inputs alone when the message is not in the expected form. */
  public static boolean readInto(String message, OperatorSelectionIOInputs inputs) {
    int firstSeparator = message.indexOf(SEPARATOR);
    int secondSeparator = message.indexOf(SEPARATOR, firstSeparator + 1);
    if (firstSeparator == NOT_FOUND || secondSeparator == NOT_FOUND) {
      return false;
    }
    long sequence = parseSequence(message.substring(0, firstSeparator));
    if (sequence < 0) {
      return false;
    }
    inputs.sequence = sequence;
    inputs.selectedTargetId = message.substring(firstSeparator + 1, secondSeparator);
    inputs.pieceType = message.substring(secondSeparator + 1);
    return true;
  }

  public static String write(long sequence, String targetId, String pieceType) {
    return Long.toString(sequence) + SEPARATOR + targetId + SEPARATOR + pieceType;
  }

  private static long parseSequence(String text) {
    try {
      return Long.parseLong(text);
    } catch (NumberFormatException notANumber) {
      return NOT_FOUND;
    }
  }
}
