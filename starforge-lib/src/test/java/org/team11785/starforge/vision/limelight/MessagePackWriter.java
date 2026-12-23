package org.team11785.starforge.vision.limelight;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** Writes the little MessagePack a Limelight frame needs: small maps, arrays, text and numbers. */
class MessagePackWriter {
  private static final int SMALL_MAP = 0x80;
  private static final int SMALL_ARRAY = 0x90;
  private static final int SMALL_TEXT = 0xA0;
  private static final int FLOAT_64 = 0xCB;

  private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
  private final DataOutputStream out = new DataOutputStream(bytes);

  MessagePackWriter map(int entries) {
    return tag(SMALL_MAP | entries);
  }

  MessagePackWriter array(int elements) {
    return tag(SMALL_ARRAY | elements);
  }

  MessagePackWriter entry(String key, double value) {
    return text(key).number(value);
  }

  MessagePackWriter entry(String key, double[] values) {
    text(key).array(values.length);
    for (double value : values) {
      number(value);
    }
    return this;
  }

  MessagePackWriter text(String text) {
    byte[] encoded = text.getBytes(StandardCharsets.UTF_8);
    tag(SMALL_TEXT | encoded.length);
    try {
      out.write(encoded);
    } catch (IOException impossible) {
      throw new UncheckedIOException(impossible);
    }
    return this;
  }

  byte[] toBytes() {
    return bytes.toByteArray();
  }

  private MessagePackWriter number(double value) {
    tag(FLOAT_64);
    try {
      out.writeDouble(value);
    } catch (IOException impossible) {
      throw new UncheckedIOException(impossible);
    }
    return this;
  }

  private MessagePackWriter tag(int tag) {
    try {
      out.writeByte(tag);
    } catch (IOException impossible) {
      throw new UncheckedIOException(impossible);
    }
    return this;
  }
}
