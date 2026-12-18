import tempfile
from pathlib import Path

from starforge_tools.io.robotsim.sim_paths import SimPaths

WORK_DIRECTORY_PREFIX = "starforge-sim-"
LOGS_DIRECTORY = "logs"
REPLAY_SUFFIX = "_sim"
LOG_EXTENSION = ".wpilog"


def new_work_directory() -> Path:
    return Path(tempfile.mkdtemp(prefix=WORK_DIRECTORY_PREFIX))


def link_deploy(paths: SimPaths, work_dir: Path) -> None:
    """The robot reads src/main/deploy under its working directory on a laptop (AprilTag JSON,
    PathPlanner), so the repo's deploy folder is linked into the work directory."""
    link = work_dir / "src" / "main" / "deploy"
    link.parent.mkdir(parents=True, exist_ok=True)
    if link.is_symlink() or link.exists():
        link.unlink()
    link.symlink_to(paths.deploy_dir)


def newest_log(work_dir: Path) -> Path:
    logs = sorted((work_dir / LOGS_DIRECTORY).glob("*" + LOG_EXTENSION), key=modified_time)
    if not logs:
        raise OSError(f"the sim wrote no log in {work_dir / LOGS_DIRECTORY}")
    return logs[-1]


def modified_time(path: Path) -> float:
    return path.stat().st_mtime


def replay_output(log: Path) -> Path:
    """AdvantageKit writes the replayed log next to the source with a _sim suffix."""
    return log.with_name(log.stem + REPLAY_SUFFIX + LOG_EXTENSION)
