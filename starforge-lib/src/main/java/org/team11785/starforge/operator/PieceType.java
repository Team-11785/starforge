package org.team11785.starforge.operator;

/**
 * A kind of game piece the operator can choose, for example a cone or a cube. The color is a packed
 * {@code 0xRRGGBB} ({@code RgbColor}) used by the LEDs and the app.
 */
public record PieceType(String id, int rgbColor) {}
