import os
import struct

FIN = 0x80
TEXT_OPCODE = 0x1
BINARY_OPCODE = 0x2
CLOSE_OPCODE = 0x8
MASK_BIT = 0x80
SHORT_LENGTH_LIMIT = 126
MEDIUM_LENGTH_LIMIT = 0x10000
MEDIUM_LENGTH_MARKER = 126
LONG_LENGTH_MARKER = 127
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
