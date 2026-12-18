import os
import subprocess
import sys

from starforge_tools.io.robotsim.sim_paths import SimPaths

GRADLE_SIM_TASK = "simulateExternalJavaRelease"


def build_robot(paths: SimPaths) -> None:
    """Builds the desktop robot jar and JNI libraries with the robot's own Gradle wrapper."""
    environment = dict(os.environ, JAVA_HOME=str(paths.java_home))
    subprocess.run(
        ["./gradlew", "-q", GRADLE_SIM_TASK], cwd=paths.repo_root, env=environment, check=True, stdout=sys.stderr
    )
