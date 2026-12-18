"""Writes minimal .wpilog files: synthetic logs for tests and fixtures."""
import struct
from dataclasses import dataclass, field

WPILOG_MAGIC = b"WPILOG"
WPILOG_VERSION = 0x0100
CONTROL_ENTRY = 0
START_CONTROL_TYPE = 0
FULL_WIDTH_RECORD_HEADER = 0x7F
MICROSECONDS_PER_SECOND = 1_000_000


def length_prefixed(text):
    encoded = text.encode()
    return struct.pack("<I", len(encoded)) + encoded


def record(entry, timestamp_us, payload):
    return (
        bytes([FULL_WIDTH_RECORD_HEADER])
        + struct.pack("<IIQ", entry, len(payload), timestamp_us)
        + payload
    )


@dataclass
class WpilogWriter:
    """Collects entries and records in memory; save() writes the file."""

    records: list = field(default_factory=list)
    entry_ids: dict = field(default_factory=dict)

    def start_entry(self, name, kind):
        entry = len(self.entry_ids) + 1
        self.entry_ids[name] = entry
        payload = (
            bytes([START_CONTROL_TYPE])
            + struct.pack("<I", entry)
            + length_prefixed(name)
            + length_prefixed(kind)
            + length_prefixed("")
        )
        self.records.append(record(CONTROL_ENTRY, 0, payload))
        return entry

    def append_doubles(self, name, times_s, values):
        entry = self.entry_ids.get(name) or self.start_entry(name, "double")
        for time_s, value in zip(times_s, values):
            timestamp_us = round(time_s * MICROSECONDS_PER_SECOND)
            self.records.append(record(entry, timestamp_us, struct.pack("<d", value)))

    def append_strings(self, name, times_s, values):
        entry = self.entry_ids.get(name) or self.start_entry(name, "string")
        for time_s, value in zip(times_s, values):
            timestamp_us = round(time_s * MICROSECONDS_PER_SECOND)
            self.records.append(record(entry, timestamp_us, value.encode()))

    def append_payloads(self, name, kind, times_s, payloads):
        """Already encoded values of any type, such as struct:Pose2d or boolean."""
        entry = self.entry_ids.get(name) or self.start_entry(name, kind)
        for time_s, payload in zip(times_s, payloads):
            timestamp_us = round(time_s * MICROSECONDS_PER_SECOND)
            self.records.append(record(entry, timestamp_us, payload))

    def file_bytes(self):
        header = WPILOG_MAGIC + struct.pack("<H", WPILOG_VERSION) + length_prefixed("")
        return header + b"".join(self.records)

    def save(self, path):
        with open(path, "wb") as log_file:
            log_file.write(self.file_bytes())
