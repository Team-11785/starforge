import json
import os

from starforge_tools.analysis.cad.cad_summary import cad_summary
from starforge_tools.cli.cad.advantage_scope_config import advantage_scope_config
from starforge_tools.cli.cad.cad_constants_java_renderer import CadConstantsJavaRenderer, class_name
from starforge_tools.cli.cad.cad_report_text import cad_report_text

JSON_INDENT = 2
ROBOT_FOLDER_PREFIX = "Robot_"
BASE_MODEL = "model.glb"


def write_text(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as file:
        file.write(text)


def json_text(value):
    return json.dumps(value, indent=JSON_INDENT, ensure_ascii=False) + "\n"


def component_model_name(index):
    return f"model_{index}.glb"


class CadOutputWriter:
    """Writes `java/`, `Robot_<name>/` (AdvantageScope), `report.md` and `cad.json` under one folder."""

    def __init__(self, directory, robot_name, java_package):
        self.directory = directory
        self.robot_name = robot_name
        self.renderer = CadConstantsJavaRenderer(java_package)

    @property
    def robot_directory(self):
        return os.path.join(self.directory, ROBOT_FOLDER_PREFIX + self.robot_name)

    def write_java(self, analysis):
        for mechanism in analysis.mechanisms:
            path = os.path.join(self.directory, "java", class_name(mechanism) + ".java")
            write_text(path, self.renderer.render(mechanism, analysis.source))

    def write_advantage_scope(self, analysis, models):
        config = advantage_scope_config(self.robot_name, analysis.source.url, len(analysis.components))
        write_text(os.path.join(self.robot_directory, "config.json"), json_text(config))
        if models is None:
            return
        base_model, component_models = models
        self._write_bytes(BASE_MODEL, base_model)
        for index, model in enumerate(component_models):
            self._write_bytes(component_model_name(index), model)

    def _write_bytes(self, name, data):
        with open(os.path.join(self.robot_directory, name), "wb") as file:
            file.write(data)

    def write(self, analysis, models):
        self.write_java(analysis)
        self.write_advantage_scope(analysis, models)
        write_text(os.path.join(self.directory, "report.md"), cad_report_text(analysis))
        write_text(os.path.join(self.directory, "cad.json"), json_text(cad_summary(analysis)))
