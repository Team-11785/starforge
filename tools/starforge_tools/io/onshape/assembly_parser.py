import numpy as np

from starforge_tools.io.cad.cad_mate import CadMate
from starforge_tools.io.cad.cad_occurrence import CadOccurrence
from starforge_tools.io.cad.mate_type import MateType
from starforge_tools.io.cad.part_reference import PartReference
from starforge_tools.io.onshape.mate_limit_parser import limits_of

PART = "Part"
ASSEMBLY = "Assembly"
MATE_FEATURE = "mate"
GROUP_FEATURE = "mateGroup"
MATRIX_SIZE = 4


def matrix_of(flat):
    return np.array(flat, dtype=float).reshape(MATRIX_SIZE, MATRIX_SIZE)


def connector_frame(mated_cs):
    """A mate connector (axes and origin in its occurrence's frame) as a 4x4 matrix."""
    frame = np.eye(MATRIX_SIZE)
    frame[:3, 0] = mated_cs["xAxis"]
    frame[:3, 1] = mated_cs["yAxis"]
    frame[:3, 2] = mated_cs["zAxis"]
    frame[:3, 3] = mated_cs["origin"]
    return frame


def sub_assembly_key(document_id, element_id, microversion, configuration):
    return document_id, element_id, microversion, configuration or ""


class AssemblyParser:
    """Turns `GET /assemblies/...` (plus `/features` for limits) into placed parts and mates.
    Sub-assemblies are walked to their parts; their own mates are not read (they move as one)."""

    def __init__(self, definition, features_by_id):
        self.definition = definition
        self.features_by_id = features_by_id
        self.sub_assemblies = {self._key_of(sub): sub for sub in definition.get("subAssemblies", [])}
        self.notes = []

    def _key_of(self, sub):
        return sub_assembly_key(sub["documentId"], sub["elementId"], sub.get("documentMicroversion", ""),
                                sub.get("fullConfiguration", sub.get("configuration", "")))

    def _instance_at(self, path):
        instances = self.definition["rootAssembly"]["instances"]
        instance = None
        for depth, instance_id in enumerate(path):
            instance = next((candidate for candidate in instances if candidate["id"] == instance_id), None)
            if instance is None or depth == len(path) - 1:
                return instance
            instances = self._children_of(instance)
        return instance

    def _children_of(self, instance):
        key = sub_assembly_key(instance["documentId"], instance["elementId"], instance.get("documentMicroversion", ""),
                               instance.get("fullConfiguration", instance.get("configuration", "")))
        return self.sub_assemblies.get(key, {}).get("instances", [])

    def _part_of(self, instance):
        return PartReference(instance["documentId"], instance.get("documentMicroversion", ""), instance["elementId"],
                             instance["partId"], instance.get("fullConfiguration", instance.get("configuration", "")),
                             instance.get("documentVersion", ""))

    def _occurrence(self, entry):
        path = tuple(entry["path"])
        instance = self._instance_at(path)
        if instance is None or instance.get("type") != PART or instance.get("suppressed"):
            return None
        return CadOccurrence(path, instance.get("name", path[-1]), self._part_of(instance),
                             matrix_of(entry["transform"]), bool(entry.get("fixed", False)))

    def occurrences(self):
        parsed = (self._occurrence(entry) for entry in self.definition["rootAssembly"].get("occurrences", []))
        return tuple(occurrence for occurrence in parsed if occurrence is not None)

    def _group(self, feature):
        data = feature["featureData"]
        paths = tuple(tuple(member["occurrence"]) for member in data.get("occurrences", []))
        return CadMate(feature["id"], data.get("name", feature["id"]), MateType.GROUP, GROUP_FEATURE, group_paths=paths)

    def _mate(self, feature):
        data = feature["featureData"]
        raw_type = data.get("mateType", "")
        first, second = data["matedEntities"][:2]
        limits = limits_of(self.features_by_id.get(feature["id"], {}), raw_type)
        return CadMate(feature["id"], data.get("name", feature["id"]), MateType.of(raw_type), raw_type,
                       tuple(first["matedOccurrence"]), tuple(second["matedOccurrence"]),
                       connector_frame(first["matedCS"]), connector_frame(second["matedCS"]), limits)

    def _feature(self, feature):
        if feature.get("suppressed"):
            return None
        if feature.get("featureType") == GROUP_FEATURE:
            return self._group(feature)
        if feature.get("featureType") == MATE_FEATURE:
            return self._mate(feature)
        return None

    def mates(self):
        parsed = (self._feature(feature) for feature in self.definition["rootAssembly"].get("features", []))
        return tuple(mate for mate in parsed if mate is not None)
