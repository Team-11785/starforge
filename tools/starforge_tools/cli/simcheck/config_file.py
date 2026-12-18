import json
import tomllib
from pathlib import Path

JSON_SUFFIX = ".json"


def read_config_file(path: str) -> dict:
    """A TOML file, or JSON when the name ends in .json."""
    file = Path(path)
    if file.suffix == JSON_SUFFIX:
        return json.loads(file.read_text())
    with open(file, "rb") as handle:
        return tomllib.load(handle)
