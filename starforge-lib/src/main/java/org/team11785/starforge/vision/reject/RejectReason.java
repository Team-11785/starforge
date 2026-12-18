package org.team11785.starforge.vision.reject;

/** Why a vision pose was dropped, logged per pose under {@code Vision/<camera>/RejectReason}. */
public enum RejectReason {
  /** Not rejected. */
  NONE,
  NO_TAGS,
  AMBIGUOUS,
  OFF_THE_FLOOR,
  OUT_OF_FIELD,
  TOO_FAR,
  SPINNING_TOO_FAST,
  STALE
}
