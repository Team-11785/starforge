import json
import os
from dataclasses import dataclass
from pathlib import Path

DEFAULT_JAVA_HOME = "~/wpilib/2027/jdk"
JAVA_HOME_OVERRIDE_ENV = "JAVA_HOME_OVERRIDE"
JNI_DIRECTORY = "build/jni/release"
INSTALL_DIRECTORY = "build/install"
SIM_DESCRIPTION = "build/sim/java.json"
DEPLOY_DIRECTORY = "src/main/deploy"
HAL_WEBSOCKET_EXTENSION = "libhalsim_ws_server.so"


@dataclass(frozen=True)
class SimPaths:
    """Where a robot repo keeps what its desktop sim needs."""

    repo_root: Path
    java_home: Path

    @classmethod
    def for_repo(cls, repo_root: str, java_home: str = "") -> "SimPaths":
        chosen = java_home or os.environ.get(JAVA_HOME_OVERRIDE_ENV) or DEFAULT_JAVA_HOME
        return cls(Path(repo_root).resolve(), Path(chosen).expanduser())

    @property
    def java(self) -> Path:
        return self.java_home / "bin" / "java"

    @property
    def jni_dir(self) -> Path:
        return self.repo_root / JNI_DIRECTORY

    @property
    def hal_websocket_extension(self) -> Path:
        return self.jni_dir / HAL_WEBSOCKET_EXTENSION

    @property
    def deploy_dir(self) -> Path:
        return self.repo_root / DEPLOY_DIRECTORY

    def class_path(self) -> str:
        """Every jar Gradle's installDist laid out: the robot's and its dependencies'."""
        libraries = sorted((self.repo_root / INSTALL_DIRECTORY).glob("*/lib"))
        if not libraries:
            raise OSError(f"no installed robot in {self.repo_root / INSTALL_DIRECTORY}; build it first")
        return str(libraries[0] / "*")

    def main_class(self) -> str:
        """GradleRIO describes the desktop sim to VS Code in this file."""
        return json.loads((self.repo_root / SIM_DESCRIPTION).read_text())[0]["mainClassName"]
