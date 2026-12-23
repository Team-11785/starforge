import os
import struct
from typing import Callable

FIN = 0x80
OPCODE_MASK = 0x0F
CONTINUATION_OPCODE = 0x0
TEXT_OPCODE = 0x1
CLOSE_OPCODE = 0x8
PING_OPCODE = 0x9
PONG_OPCODE = 0xA
MASK_BIT = 0x80
LENGTH_MASK = 0x7F
SHORT_LENGTH_LIMIT = 126
MEDIUM_LENGTH_LIMIT = 0x10000
MEDIUM_LENGTH_MARKER = 126
LONG_LENGTH_MARKER = 127
EXTENDED_LENGTHS = {MEDIUM_LENGTH_MARKER: (">H", 2), LONG_LENGTH_MARKER: (">Q", 8)}
MASK_SIZE = 4


def length_bytes(length: int) -> bytes:
    if length < SHORT_LENGTH_LIMIT:
        return bytes([MASK_BIT | length])
    if length < MEDIUM_LENGTH_LIMIT:
        return bytes([MASK_BIT | MEDIUM_LENGTH_MARKER]) + struct.pack(">H", length)
    return bytes([MASK_BIT | LONG_LENGTH_MARKER]) + struct.pack(">Q", length)


def masked(payload: bytes, mask: bytes) -> bytes:
    return bytes(byte ^ mask[index % MASK_SIZE] for index, byte in enumerate(payload))


def client_frame(opcode: int, payload: bytes, mask: bytes = b"") -> bytes:
    """One final frame from a client; RFC 6455 requires client frames to be masked."""
    mask = mask or os.urandom(MASK_SIZE)
    return bytes([FIN | opcode]) + length_bytes(len(payload)) + mask + masked(payload, mask)


def read_frame(read: Callable[[int], bytes]) -> tuple:
    """One server frame as (final, opcode, payload); server frames are never masked."""
    first, second = read(2)
    length = second & LENGTH_MASK
    if length in EXTENDED_LENGTHS:
        layout, size = EXTENDED_LENGTHS[length]
        length = struct.unpack(layout, read(size))[0]
    return bool(first & FIN), first & OPCODE_MASK, read(length)
