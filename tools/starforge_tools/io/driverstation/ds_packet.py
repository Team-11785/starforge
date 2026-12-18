import struct

from starforge_tools.io.driverstation.joystick_state import JoystickState
from starforge_tools.io.driverstation.xbox_layout import XBOX_AXIS_COUNT, XBOX_BUTTON_COUNT

HEADER_FORMAT = ">HBBBB"
TAG_FORMAT_VERSION = 0x01
NO_REQUEST = 0x00
JOYSTICK_TAG = 0x0C
NO_POV_HATS = 0
AXIS_SCALE = 127
BITS_PER_BYTE = 8
SEQUENCE_MASK = 0xFFFF


def axis_byte(value: float) -> bytes:
    clamped = max(-1.0, min(1.0, value))
    return struct.pack("b", round(clamped * AXIS_SCALE))


def button_bytes(buttons: tuple) -> bytes:
    mask = sum(1 << (button - 1) for button in buttons)
    return mask.to_bytes((XBOX_BUTTON_COUNT + BITS_PER_BYTE - 1) // BITS_PER_BYTE, "big")


def joystick_tag(joystick: JoystickState) -> bytes:
    axes = b"".join(axis_byte(joystick.axes.get(index, 0.0)) for index in range(XBOX_AXIS_COUNT))
    body = (
        bytes([JOYSTICK_TAG, XBOX_AXIS_COUNT])
        + axes
        + bytes([XBOX_BUTTON_COUNT])
        + button_bytes(joystick.buttons)
        + bytes([NO_POV_HATS])
    )
    return bytes([len(body)]) + body


def ds_packet(sequence: int, control_byte: int, station_byte: int, joysticks: tuple) -> bytes:
    """One UDP packet in the real Driver Station's format, as halsim_ds_socket reads it."""
    header = struct.pack(
        HEADER_FORMAT, sequence & SEQUENCE_MASK, TAG_FORMAT_VERSION, control_byte, NO_REQUEST, station_byte
    )
    return header + b"".join(joystick_tag(joystick) for joystick in joysticks)
