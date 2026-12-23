"""Reads AdvantageKit/WPILib .wpilog and .wpilogxz files. Needs nothing but Python 3."""
import lzma
import struct
from collections import defaultdict

WPILOG_MAGIC = b"WPILOG"
XZ_MAGIC = b"\xfd7zXZ\x00"
XZ_CHUNK_BYTES = 1 << 16
EXTRA_HEADER_LENGTH_OFFSET = 8
EXTRA_HEADER_START = 12
CONTROL_ENTRY = 0
START_CONTROL_TYPE = 0
DOUBLE_SIZE = 8
STRUCT_PREFIX = "struct:"
ARRAY_SUFFIX = "[]"
ALL_DOUBLE_STRUCTS = frozenset(
    {
        "Rotation2d",
        "Translation2d",
        "Pose2d",
        "Transform2d",
        "Twist2d",
        "ChassisAccelerations",
        "ChassisSpeeds",
        "ChassisVelocities",
        "MeasurementStdDevs",
        "SwerveModuleAcceleration",
        "SwerveModuleVelocity",
        "SwerveModuleState",
        "SwerveModulePosition",
        "Translation3d",
        "Rotation3d",
        "Quaternion",
        "Pose3d",
        "Transform3d",
    }
)


def decompressed(data):
    """The log inside an XZ stream, up to where it breaks off: a robot that loses power never
    finishes the stream."""
    decompressor = lzma.LZMADecompressor()
    parts = []
    try:
        for start in range(0, len(data), XZ_CHUNK_BYTES):
            if decompressor.eof:
                break
            parts.append(decompressor.decompress(data[start : start + XZ_CHUNK_BYTES]))
    except lzma.LZMAError:
        pass
    return b"".join(parts)


def log_bytes(path):
    with open(path, "rb") as log_file:
        data = log_file.read()
    return decompressed(data) if data.startswith(XZ_MAGIC) else data


def read_wpilog(path):
    """Returns {entry name: (type, [(timestamp_us, payload bytes), ...])}."""
    data = log_bytes(path)
    if data[: len(WPILOG_MAGIC)] != WPILOG_MAGIC:
        raise ValueError(f"{path} is not a WPILOG file")
    extra_header_length = struct.unpack_from("<I", data, EXTRA_HEADER_LENGTH_OFFSET)[0]
    return read_records(data, EXTRA_HEADER_START + extra_header_length)


def read_records(data, offset):
    entries = {}
    records = defaultdict(list)
    while offset < len(data):
        lengths = data[offset]
        id_length = (lengths & 0x3) + 1
        size_length = ((lengths >> 2) & 0x3) + 1
        time_length = ((lengths >> 4) & 0x7) + 1
        offset += 1
        if offset + id_length + size_length + time_length > len(data):
            break
        entry = int.from_bytes(data[offset : offset + id_length], "little")
        offset += id_length
        size = int.from_bytes(data[offset : offset + size_length], "little")
        offset += size_length
        timestamp = int.from_bytes(data[offset : offset + time_length], "little")
        offset += time_length
        payload = data[offset : offset + size]
        offset += size
        if len(payload) < size:
            break
        if entry == CONTROL_ENTRY:
            read_control_record(payload, entries)
        elif entry in entries:
            records[entry].append((timestamp, payload))
    return {name: (kind, records[entry]) for entry, (name, kind) in entries.items()}


def read_control_record(payload, entries):
    if payload[0] != START_CONTROL_TYPE:
        return
    entry = struct.unpack_from("<I", payload, 1)[0]
    name_length = struct.unpack_from("<I", payload, 5)[0]
    name = payload[9 : 9 + name_length].decode()
    type_offset = 9 + name_length
    type_length = struct.unpack_from("<I", payload, type_offset)[0]
    kind = payload[type_offset + 4 : type_offset + 4 + type_length].decode()
    entries[entry] = (name.lstrip("/"), kind)


def is_all_double_struct(kind):
    if not kind.startswith(STRUCT_PREFIX):
        return False
    return kind[len(STRUCT_PREFIX) :].removesuffix(ARRAY_SUFFIX) in ALL_DOUBLE_STRUCTS


def unpack_all(code, item_size, payload):
    return list(struct.unpack(f"<{len(payload) // item_size}{code}", payload))


def decode_numbers(kind, payload):
    """Returns the numbers in one record as a list, or None for types that are not numeric.

    Structs made only of doubles (Rotation2d, Pose2d, SwerveModuleState, ...) are flattened in
    field order, so a Rotation2d is its angle in radians.
    """
    if kind == "double":
        return list(struct.unpack("<d", payload))
    if kind == "float":
        return list(struct.unpack("<f", payload))
    if kind == "int64":
        return list(struct.unpack("<q", payload))
    if kind == "boolean":
        return [float(payload[0])]
    if kind == "double[]":
        return unpack_all("d", DOUBLE_SIZE, payload)
    if kind == "float[]":
        return unpack_all("f", 4, payload)
    if kind == "int64[]":
        return unpack_all("q", 8, payload)
    if kind == "boolean[]":
        return [float(byte) for byte in payload]
    if is_all_double_struct(kind) and len(payload) % DOUBLE_SIZE == 0:
        return unpack_all("d", DOUBLE_SIZE, payload)
    return None


def numeric_series(log, name, index=0):
    """Returns [(timestamp_us, number at index)] for an entry, or [] if missing or not numeric."""
    if name not in log:
        return []
    kind, records = log[name]
    series = []
    for timestamp, payload in records:
        numbers = decode_numbers(kind, payload)
        if numbers and index < len(numbers):
            series.append((timestamp, numbers[index]))
    return series
