import struct

FIXINT_LIMIT = 0x80
NEGATIVE_FIXINT_LIMIT = -32
FIXSTR_LIMIT = 32
FIXARRAY_LIMIT = 16
FIXSTR = 0xA0
FIXARRAY = 0x90
ARRAY16 = 0xDC
STR8 = 0xD9
STR16 = 0xDA
UINT_CODES = ((0xFF, 0xCC, ">B"), (0xFFFF, 0xCD, ">H"), (0xFFFFFFFF, 0xCE, ">I"), (0xFFFFFFFFFFFFFFFF, 0xCF, ">Q"))
INT64 = 0xD3
STR8_LIMIT = 0x100


def pack_int(value: int) -> bytes:
    if 0 <= value < FIXINT_LIMIT:
        return bytes([value])
    if NEGATIVE_FIXINT_LIMIT <= value < 0:
        return struct.pack(">b", value)
    if value < 0:
        return bytes([INT64]) + struct.pack(">q", value)
    for limit, code, layout in UINT_CODES:
        if value <= limit:
            return bytes([code]) + struct.pack(layout, value)
    raise ValueError(f"{value} does not fit in 64 bits")


def pack_str(text: str) -> bytes:
    encoded = text.encode()
    if len(encoded) < FIXSTR_LIMIT:
        return bytes([FIXSTR | len(encoded)]) + encoded
    if len(encoded) < STR8_LIMIT:
        return bytes([STR8, len(encoded)]) + encoded
    return bytes([STR16]) + struct.pack(">H", len(encoded)) + encoded


def pack_array(items: list) -> bytes:
    """MessagePack for a list of ints and strs, the only shapes an NT4 value message needs."""
    header = bytes([FIXARRAY | len(items)]) if len(items) < FIXARRAY_LIMIT else bytes([ARRAY16]) + struct.pack(">H", len(items))
    return header + b"".join(pack_item(item) for item in items)


def pack_item(item) -> bytes:
    if isinstance(item, str):
        return pack_str(item)
    return pack_int(item)
