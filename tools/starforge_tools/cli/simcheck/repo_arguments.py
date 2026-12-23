from pathlib import Path

from starforge_tools.cli.simcheck.config_loading import DEFAULT_CONFIG_PATH, load_sim_check_config
from starforge_tools.cli.simcheck.sim_check_config import SimCheckConfig
from starforge_tools.io.robotsim.robot_build import build_robot
from starforge_tools.io.robotsim.sim_paths import SimPaths


def add_repo_arguments(parser) -> None:
    parser.add_argument("--repo", default=".", help="the robot repo (default: the current directory)")
    parser.add_argument("--config", help=f"the robot's sim config (default: <repo>/{DEFAULT_CONFIG_PATH})")
    parser.add_argument("--java-home", default="",
                        help="JDK for Gradle and the sim (default: $JAVA_HOME_OVERRIDE or ~/wpilib/2027/jdk)")
    parser.add_argument("--no-build", action="store_true", help="use the robot program already in build/install")


def config_of(args) -> SimCheckConfig:
    return load_sim_check_config(args.config or str(Path(args.repo) / DEFAULT_CONFIG_PATH))


def prepared_paths(args, config: SimCheckConfig) -> SimPaths:
    paths = SimPaths.for_repo(args.repo, args.java_home or config.settings.java_home)
    if not args.no_build:
        build_robot(paths)
    return paths
