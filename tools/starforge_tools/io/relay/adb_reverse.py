import shutil
import subprocess

ADB = "adb"
ADB_TIMEOUT_S = 10.0


def adb_reverse_command(device_port: int, laptop_port: int, adb_path: str = ADB) -> list:
    """The pad's localhost:device_port reaches the laptop's laptop_port over the USB cable."""
    return [adb_path, "reverse", f"tcp:{device_port}", f"tcp:{laptop_port}"]


def find_adb():
    return shutil.which(ADB)


def run_adb_reverse(device_port: int, laptop_port: int, adb_path: str, run=subprocess.run) -> str:
    """Runs `adb reverse`; returns an empty string on success, else what adb said."""
    result = run(adb_reverse_command(device_port, laptop_port, adb_path),
                 capture_output=True, text=True, timeout=ADB_TIMEOUT_S)
    if result.returncode == 0:
        return ""
    return (result.stderr or result.stdout).strip() or f"adb exited with {result.returncode}"
