import os
import signal
import subprocess
import time
from pathlib import Path

from starforge_tools.io.robotsim.sim_paths import SimPaths
from starforge_tools.io.robotsim.work_directory import link_deploy

STARTUP_MESSAGE = "Robot program startup complete"
CONSOLE_FILE = "sim.out"
STARTUP_POLL_S = 0.2
STOP_TIMEOUT_S = 30.0
CONSOLE_TAIL_CHARS = 4000


def robot_command(paths: SimPaths) -> list:
    return [str(paths.java), f"-Djava.library.path={paths.jni_dir}", "-cp", paths.class_path(), paths.main_class()]


def robot_environment(paths: SimPaths, extra: dict) -> dict:
    return dict(os.environ, LD_LIBRARY_PATH=str(paths.jni_dir), **extra)


class RobotProcess:
    """The robot program running headless in a work directory; its console goes to sim.out there and
    its AdvantageKit logs to logs/."""

    def __init__(self, paths: SimPaths, work_dir: Path, console_name: str = CONSOLE_FILE):
        self.paths = paths
        self.work_dir = work_dir
        self.console = work_dir / console_name
        self.process = None

    def start(self, extra_environment: dict) -> "RobotProcess":
        link_deploy(self.paths, self.work_dir)
        with open(self.console, "w") as console:
            self.process = subprocess.Popen(
                robot_command(self.paths),
                cwd=self.work_dir,
                env=robot_environment(self.paths, extra_environment),
                stdout=console,
                stderr=subprocess.STDOUT,
            )
        return self

    def console_text(self) -> str:
        return self.console.read_text(errors="replace") if self.console.exists() else ""

    def wait_for_startup(self, timeout_s: float) -> None:
        deadline = time.monotonic() + timeout_s
        while time.monotonic() < deadline:
            if STARTUP_MESSAGE in self.console_text():
                return
            if self.process.poll() is not None:
                raise OSError("the robot exited during startup:\n" + self.console_text()[-CONSOLE_TAIL_CHARS:])
            time.sleep(STARTUP_POLL_S)
        self.stop()
        raise OSError(f"the robot did not start within {timeout_s:.0f} s; see {self.console}")

    def wait(self, timeout_s: float) -> None:
        """Lets the robot run to its own end (a replay stops at the end of the log)."""
        try:
            self.process.wait(timeout_s)
        except subprocess.TimeoutExpired:
            self.stop()

    def stop(self) -> None:
        if self.process.poll() is None:
            self.process.send_signal(signal.SIGTERM)
        try:
            self.process.wait(STOP_TIMEOUT_S)
        except subprocess.TimeoutExpired:
            self.process.kill()
            self.process.wait()
