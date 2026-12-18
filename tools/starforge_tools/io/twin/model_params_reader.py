import json
import os

try:
    import tomllib
except ModuleNotFoundError:
    tomllib = None

from starforge_tools.analysis.twin.model_params import DEFAULT_GAIN_UNITS, ModelParams

TOML_EXTENSION = ".toml"
DEFAULT_MOTOR_COUNT = 1


def parsed_file(path):
    if os.path.splitext(path)[1].lower() == TOML_EXTENSION:
        if tomllib is None:
            raise ValueError(f"{path}: TOML params need Python 3.11+; use JSON")
        with open(path, "rb") as params_file:
            return tomllib.load(params_file)
    with open(path) as params_file:
        return json.load(params_file)


def optional_float(data, key):
    return None if data.get(key) is None else float(data[key])


def model_params_from(data):
    """Reads a config params file, or `starforge fit --json` output (its gains sit under
    "gains"; fitted gains are already in the log's units)."""
    gains = data.get("gains", data)
    return ModelParams(
        ks=float(gains.get("kS", 0.0)),
        kv=optional_float(gains, "kV"),
        ka=optional_float(gains, "kA"),
        kg=float(gains.get("kG", 0.0)),
        gravity=data.get("gravity", "none"),
        units=data.get("units", DEFAULT_GAIN_UNITS),
        motor=data.get("motor"),
        gear_ratio=optional_float(data, "gear_ratio"),
        motor_count=int(data.get("motor_count", DEFAULT_MOTOR_COUNT)),
        radius_m=optional_float(data, "radius_m"),
        inertia=optional_float(data, "inertia"),
        stator_limit_amps=optional_float(data, "stator_limit_amps"),
    )


def read_model_params(path):
    return model_params_from(parsed_file(path))
