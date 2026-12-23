import os
import struct
import tempfile

from starforge_tools.io.wpilog_reader import read_wpilog
from starforge_tools.io.wpilog_writer import WpilogWriter

ENABLED_KEY = "DriverStation/Enabled"
ROBOT_MODE_KEY = "DriverStation/RobotMode"
AUTONOMOUS = "AUTONOMOUS"
TELEOPERATED = "TELEOPERATED"


def boolean_payloads(values):
    return [bytes([1 if value else 0]) for value in values]


def pose_payloads(poses):
    return [struct.pack("<3d", *pose) for pose in poses]


def append_booleans(writer, name, times_s, values):
    writer.append_payloads(name, "boolean", times_s, boolean_payloads(values))


def append_poses(writer, name, times_s, poses):
    writer.append_payloads(name, "struct:Pose2d", times_s, pose_payloads(poses))


def append_auto_flags(writer, enabled_changes, mode_changes):
    """Changes are [(time_s, flag)] and [(time_s, robot mode)], logged only when they change, as AdvantageKit does."""
    append_booleans(writer, ENABLED_KEY, *zip(*enabled_changes))
    writer.append_strings(ROBOT_MODE_KEY, *zip(*mode_changes))


def read_back(writer):
    """Saves the writer to a temp file and reads it with the real reader."""
    with tempfile.TemporaryDirectory() as directory:
        path = os.path.join(directory, "sim.wpilog")
        writer.save(path)
        return read_wpilog(path)
