from pathlib import Path

from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.plan_player import play_plan
from starforge_tools.io.robotsim.robot_process import RobotProcess
from starforge_tools.io.robotsim.sim_paths import SimPaths
from starforge_tools.io.robotsim.sim_settings import SimSettings
from starforge_tools.io.robotsim.work_directory import newest_log, replay_output

HALSIM_EXTENSIONS_ENV = "HALSIM_EXTENSIONS"
SIM_MODE_ENV = "ROBOT_SIM_MODE"
REPLAY_MODE = "REPLAY"
REPLAY_LOG_ENV = "AKIT_LOG_PATH"
REPLAY_CONSOLE = "replay.out"
CONSOLE_TAIL_CHARS = 2000


class SimSession:
    """Runs the built robot jar: a sim driven through a DS plan, or a replay of a log."""

    def __init__(self, paths: SimPaths, settings: SimSettings):
        self.paths = paths
        self.settings = settings

    def record(self, plan: DsPlan, work_dir: Path) -> Path:
        work_dir.mkdir(parents=True, exist_ok=True)
        robot = RobotProcess(self.paths, work_dir).start({HALSIM_EXTENSIONS_ENV: str(self.paths.hal_websocket_extension)})
        try:
            robot.wait_for_startup(self.settings.startup_timeout_s)
            play_plan(plan, self.settings)
        finally:
            robot.stop()
        return newest_log(work_dir)

    def replay(self, log: Path, work_dir: Path) -> Path:
        work_dir.mkdir(parents=True, exist_ok=True)
        environment = {SIM_MODE_ENV: REPLAY_MODE, REPLAY_LOG_ENV: str(log)}
        robot = RobotProcess(self.paths, work_dir, REPLAY_CONSOLE).start(environment)
        robot.wait(self.settings.replay_timeout_s)
        output = replay_output(log)
        if not output.exists():
            raise OSError("replay wrote no log:\n" + robot.console_text()[-CONSOLE_TAIL_CHARS:])
        return output
