import os
import subprocess
import sys

from starforge_tools.io.robotsim.sim_paths import SimPaths

GRADLE_SIM_TASKS = ("installDist", "simulateExternalJava")
SKIP_ROBOT_DOWNLOADS = ("-x", "downloadDepsPreemptively")
"""That task fetches what only the Systemcore runs."""


def build_robot(paths: SimPaths) -> None:
    """Builds the desktop robot program and JNI libraries with the robot's own Gradle wrapper."""
    environment = dict(os.environ, JAVA_HOME=str(paths.java_home))
    command = ["./gradlew", "-q", *GRADLE_SIM_TASKS, *SKIP_ROBOT_DOWNLOADS]
    subprocess.run(command, cwd=paths.repo_root, env=environment, check=True, stdout=sys.stderr)
