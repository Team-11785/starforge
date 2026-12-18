"""Reads AdvantageKit/WPILib .wpilog files. Needs nothing but Python 3."""
import struct
from collections import defaultdict


def read_wpilog(path):
    """Returns {entry name: (type, [(timestamp_us, payload bytes), ...])}."""
    with open(path, "rb") as log_file:
        data = log_file.read()
    if data[:6] != b"WPILOG":
        raise ValueError(f"{path} is not a WPILOG file")
    extra_header_length = struct.unpack_from("<I", data, 8)[0]
    offset = 12 + extra_header_length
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
        if entry == 0:
            read_control_record(payload, entries)
        elif entry in entries:
            records[entry].append((timestamp, payload))
    return {name: (kind, records[entry]) for entry, (name, kind) in entries.items()}


def read_control_record(payload, entries):
    if payload[0] != 0:
        return
    entry = struct.unpack_from("<I", payload, 1)[0]
    name_length = struct.unpack_from("<I", payload, 5)[0]
    name = payload[9 : 9 + name_length].decode()
    type_offset = 9 + name_length
    type_length = struct.unpack_from("<I", payload, type_offset)[0]
    kind = payload[type_offset + 4 : type_offset + 4 + type_length].decode()
    entries[entry] = (name.lstrip("/"), kind)


def decode_numbers(kind, payload):
    """Returns the numbers in one record as a list, or None for types that are not numeric."""
    if kind == "double":
        return list(struct.unpack("<d", payload))
    if kind == "float":
        return list(struct.unpack("<f", payload))
    if kind == "int64":
        return list(struct.unpack("<q", payload))
    if kind == "boolean":
        return [float(payload[0])]
    if kind == "double[]":
        return list(struct.unpack(f"<{len(payload) // 8}d", payload))
    return None


def numeric_series(log, name):
    """Returns [(timestamp_us, first number)] for an entry, or [] if missing or not numeric."""
    if name not in log:
        return []
    kind, records = log[name]
    series = []
    for timestamp, payload in records:
        numbers = decode_numbers(kind, payload)
        if numbers:
            series.append((timestamp, numbers[0]))
    return series
