package org.team11785.starforge.operator;

/** The few JSON pieces {@link TargetGridJson} writes: quoted strings and numbers. */
final class JsonText {
  private static final char QUOTE = '"';
  private static final char BACKSLASH = '\\';
  private static final char FIRST_PRINTABLE = ' ';
  private static final String UNICODE_ESCAPE = "\\u%04x";

  private JsonText() {}

  static void appendString(StringBuilder json, String text) {
    json.append(QUOTE);
    for (int index = 0; index < text.length(); index++) {
      appendEscaped(json, text.charAt(index));
    }
    json.append(QUOTE);
  }

  static void appendNumber(StringBuilder json, double value) {
    if (Double.isNaN(value) || Double.isInfinite(value)) {
      throw new IllegalArgumentException("JSON has no " + value);
    }
    json.append(value);
  }

  private static void appendEscaped(StringBuilder json, char character) {
    if (character == QUOTE || character == BACKSLASH) {
      json.append(BACKSLASH).append(character);
    } else if (character < FIRST_PRINTABLE) {
      json.append(String.format(UNICODE_ESCAPE, (int) character));
    } else {
      json.append(character);
    }
  }
}
