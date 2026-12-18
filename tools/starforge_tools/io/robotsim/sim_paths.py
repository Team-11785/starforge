import os
from dataclasses import dataclass
from pathlib import Path

DEFAULT_JAVA_HOME = "~/wpilib/2026/jdk"
JAVA_HOME_OVERRIDE_ENV = "JAVA_HOME_OVERRIDE"
JNI_DIRECTORY = "build/jni/release"
JAR_DIRECTORY = "build/libs"
DEPLOY_DIRECTORY = "src/main/deploy"
DS_SOCKET_EXTENSION = "libhalsim_ds_socket.so"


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
    def ds_extension(self) -> Path:
        return self.jni_dir / DS_SOCKET_EXTENSION

    @property
    def deploy_dir(self) -> Path:
        return self.repo_root / DEPLOY_DIRECTORY

    def robot_jar(self) -> Path:
        jars = sorted((self.repo_root / JAR_DIRECTORY).glob("*.jar"))
        if not jars:
            raise OSError(f"no robot jar in {self.repo_root / JAR_DIRECTORY}; build it first")
        return jars[0]
