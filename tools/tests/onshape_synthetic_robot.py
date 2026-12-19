"""A small robot assembly as Onshape REST responses: an elevator with two stages and a wrist on the
carriage, a turret (a rigid sub-assembly) on the frame, a fastened intake and a ball-mated shock.
Expected numbers are worked out by hand in test_cad_pipeline.py.

Run `python -m tests.onshape_synthetic_robot` from tools/ to rewrite fixtures/onshape_synthetic_robot."""

import json
import os
import struct
import sys

from starforge_tools.io.gltf.glb_file import write_glb
from starforge_tools.io.onshape.onshape_client import ASSEMBLY_QUERY
from starforge_tools.io.onshape.response_file_name import response_file_name

DOCUMENT_ID = "d0000000000000000000000a"
WORKSPACE_ID = "w0000000000000000000000b"
ASSEMBLY_ID = "e0000000000000000000000c"
PART_STUDIO_ID = "e0000000000000000000000d"
MICROVERSION = "m0000000000000000000000e"
URL = f"https://cad.onshape.com/documents/{DOCUMENT_ID}/w/{WORKSPACE_ID}/e/{ASSEMBLY_ID}"
ELEMENT_PATH = f"d/{DOCUMENT_ID}/w/{WORKSPACE_ID}/e/{ASSEMBLY_ID}"
TURRET_ASSEMBLY_ID = "e0000000000000000000000f"
FIXTURE_DIRECTORY = os.path.join(os.path.dirname(os.path.abspath(__file__)), "fixtures", "onshape_synthetic_robot")

PARTS = {
    "Frame": ("i_frame", "JHA", 20.0, (0, 0, 0.1), (1.0, 1.0, 1.0), (0, 0, 0)),
    "Intake": ("i_intake", "JHB", 3.0, (0.4, 0, 0.1), (0.01, 0.01, 0.01), (0, 0, 0)),
    "Shock": ("i_shock", "JHC", 0.5, (0, 0, 0), (0.0001, 0.0001, 0.0001), (0, 0.2, 0.2)),
    "Stage 1": ("i_stage1", "JHD", 2.0, (0, 0, 0.5), (0.2, 0.2, 0.01), (0.1, 0, 0.05)),
    "Carriage": ("i_carriage", "JHE", 3.0, (0, 0, 0.2), (0.05, 0.05, 0.02), (0.1, 0, 0.1)),
    "Wrist": ("i_wrist", "JHF", 1.5, (0.2, 0, 0), (0.001, 0.004, 0.004), (0.15, 0, 0.4)),
    "Wrist roller": ("i_roller", "JHG", 0.0, (0, 0, 0), (0, 0, 0), (0.35, 0, 0.4)),
    "Turret ring": ("i_ring", "JHH", 4.0, (0, 0, 0), (0.05, 0.05, 0.08), (-0.2, 0, 0.3)),
    "Turret plate": ("i_plate", "JHI", 1.0, (0.1, 0, 0), (0.002, 0.002, 0.002), (-0.2, 0, 0.35)),
}
TURRET_PARTS = ("Turret ring", "Turret plate")
UP = {"xAxis": [1, 0, 0], "yAxis": [0, 1, 0], "zAxis": [0, 0, 1]}
SIDEWAYS = {"xAxis": [1, 0, 0], "yAxis": [0, 0, -1], "zAxis": [0, 1, 0]}


def translation_matrix(offset):
    x, y, z = offset
    return [1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z, 0, 0, 0, 1]


def part_instance(name):
    instance_id, part_id = PARTS[name][:2]
    return {"id": instance_id, "type": "Part", "name": name, "partId": part_id, "documentId": DOCUMENT_ID,
            "elementId": PART_STUDIO_ID, "documentMicroversion": MICROVERSION, "configuration": "default",
            "fullConfiguration": "default", "suppressed": False}


def turret_instance():
    return {"id": "i_turret", "type": "Assembly", "name": "Turret assy", "documentId": DOCUMENT_ID,
            "elementId": TURRET_ASSEMBLY_ID, "documentMicroversion": MICROVERSION, "configuration": "default",
            "fullConfiguration": "default", "suppressed": False}


def occurrence(name, path):
    return {"path": path, "transform": translation_matrix(PARTS[name][5]), "fixed": name == "Frame", "hidden": False}


def entity(path, axes, origin):
    return {"matedOccurrence": path, "matedCS": {**axes, "origin": list(origin)}}


def mate(feature_id, name, mate_type, first, second):
    return {"id": feature_id, "featureType": "mate", "suppressed": False,
            "featureData": {"name": name, "mateType": mate_type, "matedEntities": [first, second]}}


def root_features():
    return [
        mate("M1", "Intake mount", "FASTENED", entity(["i_frame"], UP, (0, 0, 0)), entity(["i_intake"], UP, (0, 0, 0))),
        mate("M2", "Elevator", "SLIDER", entity(["i_frame"], UP, (0.1, 0, 0.05)), entity(["i_stage1"], UP, (0, 0, 0))),
        mate("M3", "Elevator stage 2", "SLIDER", entity(["i_stage1"], UP, (0, 0, 0.05)),
             entity(["i_carriage"], UP, (0, 0, 0))),
        mate("M4", "Wrist", "REVOLUTE", entity(["i_carriage"], SIDEWAYS, (0.05, 0, 0.3)),
             entity(["i_wrist"], SIDEWAYS, (0, 0, 0))),
        mate("M5", "Roller mount", "FASTENED", entity(["i_wrist"], UP, (0.2, 0, 0)), entity(["i_roller"], UP, (0, 0, 0))),
        mate("M6", "Turret", "REVOLUTE", entity(["i_frame"], UP, (-0.2, 0, 0.3)),
             entity(["i_turret", "i_ring"], UP, (0, 0, 0))),
        mate("M7", "Gas shock", "BALL", entity(["i_frame"], UP, (0, 0.2, 0.2)), entity(["i_shock"], UP, (0, 0, 0))),
    ]


def assembly_definition():
    top_parts = [name for name in PARTS if name not in TURRET_PARTS]
    occurrences = [occurrence(name, [PARTS[name][0]]) for name in top_parts]
    occurrences.append({"path": ["i_turret"], "transform": translation_matrix((-0.2, 0, 0.3)), "fixed": False})
    occurrences += [occurrence(name, ["i_turret", PARTS[name][0]]) for name in TURRET_PARTS]
    return {
        "rootAssembly": {"documentId": DOCUMENT_ID, "elementId": ASSEMBLY_ID, "documentMicroversion": MICROVERSION,
                         "fullConfiguration": "default", "instances": [part_instance(name) for name in top_parts]
                         + [turret_instance()], "occurrences": occurrences, "features": root_features()},
        "subAssemblies": [{"documentId": DOCUMENT_ID, "elementId": TURRET_ASSEMBLY_ID,
                           "documentMicroversion": MICROVERSION, "fullConfiguration": "default",
                           "instances": [part_instance(name) for name in TURRET_PARTS], "features": []}],
        "parts": [],
    }


def boolean(parameter_id, value):
    return {"btType": "BTMParameterBoolean-144", "parameterId": parameter_id, "value": value}


def quantity(parameter_id, expression):
    return {"btType": "BTMParameterNullableQuantity-807", "parameterId": parameter_id, "expression": expression,
            "isNull": False}


def limited_feature(feature_id, name, minimum_id, minimum, maximum_id, maximum):
    return {"btType": "BTMMate-64", "featureId": feature_id, "name": name, "featureType": "mate",
            "parameters": [boolean("limitsEnabled", True), quantity(minimum_id, minimum), quantity(maximum_id, maximum)]}


def assembly_features():
    return {"features": [
        limited_feature("M2", "Elevator", "limitZMin", "0 mm", "limitZMax", "600 mm"),
        limited_feature("M3", "Elevator stage 2", "limitZMin", "0 in", "limitZMax", "20 in"),
        limited_feature("M4", "Wrist", "limitAxialZMin", "-90 deg", "limitAxialZMax", "120 deg"),
        {"btType": "BTMMate-64", "featureId": "M6", "name": "Turret", "featureType": "mate",
         "parameters": [boolean("limitsEnabled", False)]},
    ]}


def configuration():
    def ratio(parameter_id, name, default):
        return {"btType": "BTMConfigurationParameterQuantity-1826", "parameterId": parameter_id, "parameterName": name,
                "quantityType": "REAL", "rangeAndDefault": {"btType": "BTQuantityRange-181", "defaultValue": default,
                                                            "units": "", "minValue": 1, "maxValue": 200}}
    return {"configurationParameters": [ratio("p_wrist", "ratio_wrist", 30.0), ratio("p_elevator", "ratio_elevator", 4.0)],
            "currentConfiguration": [{"btType": "BTMParameterQuantity-147", "parameterId": "p_elevator",
                                      "expression": "5", "value": 5.0}]}


def mass_properties(name):
    _, part_id, mass, center, diagonal, _ = PARTS[name]
    inertia = [diagonal[0], 0, 0, 0, diagonal[1], 0, 0, 0, diagonal[2]]
    return {"bodies": {part_id: {"mass": [mass] * 3, "centroid": list(center) * 3, "inertia": inertia * 3,
                                 "hasMass": mass > 0, "volume": [0.001] * 3}}}


def triangle_glb(name):
    positions = struct.pack("<9f", 0, 0, 0, 0.1, 0, 0, 0, 0.1, 0)
    document = {"asset": {"version": "2.0"}, "scene": 0, "scenes": [{"nodes": [0]}],
                "nodes": [{"name": name, "mesh": 0}], "meshes": [{"primitives": [{"attributes": {"POSITION": 0}}]}],
                "accessors": [{"bufferView": 0, "componentType": 5126, "count": 3, "type": "VEC3",
                               "min": [0, 0, 0], "max": [0.1, 0.1, 0]}],
                "bufferViews": [{"buffer": 0, "byteLength": len(positions)}],
                "buffers": [{"byteLength": len(positions)}]}
    return write_glb(document, positions)


def part_path(name):
    return f"/api/v6/parts/d/{DOCUMENT_ID}/m/{MICROVERSION}/e/{PART_STUDIO_ID}/partid/{PARTS[name][1]}/massproperties"


def translation_path():
    return f"/api/v6/partstudios/d/{DOCUMENT_ID}/w/{WORKSPACE_ID}/e/{PART_STUDIO_ID}/translations"


def translation_responses(name):
    part_id = PARTS[name][1]
    body = {"formatName": "GLTF", "storeInDocument": False, "partIds": part_id, "configuration": "default"}
    started = {"id": f"tr{part_id}", "requestState": "ACTIVE", "formatName": "GLTF"}
    done = {"id": f"tr{part_id}", "requestState": "DONE", "resultExternalDataIds": [f"fid{part_id}"]}
    return [(("POST", translation_path(), None, body), started),
            (("GET", f"/api/v6/translations/tr{part_id}", None, None), done)]


def json_responses():
    responses = [
        (("GET", f"/api/v6/documents/{DOCUMENT_ID}", None, None), {"id": DOCUMENT_ID, "name": "Synthetic Robot"}),
        (("GET", f"/api/v6/documents/d/{DOCUMENT_ID}/w/{WORKSPACE_ID}/elements", {"elementId": ASSEMBLY_ID}, None),
         [{"id": ASSEMBLY_ID, "name": "Robot", "elementType": "ASSEMBLY"}]),
        (("GET", f"/api/v6/assemblies/{ELEMENT_PATH}", dict(ASSEMBLY_QUERY), None), assembly_definition()),
        (("GET", f"/api/v6/assemblies/{ELEMENT_PATH}/features", None, None), assembly_features()),
        (("GET", f"/api/v6/elements/{ELEMENT_PATH}/configuration", None, None), configuration()),
    ]
    for name in PARTS:
        query = {"useMassPropertyOverrides": "true", "configuration": "default"}
        responses.append((("GET", part_path(name), query, None), mass_properties(name)))
        responses.extend(translation_responses(name))
    return responses


def binary_responses():
    return [(f"/api/v6/documents/d/{DOCUMENT_ID}/externaldata/fid{PARTS[name][1]}", triangle_glb(name))
            for name in PARTS]


def write_responses(directory):
    os.makedirs(directory, exist_ok=True)
    for (method, path, query, body), value in json_responses():
        with open(os.path.join(directory, response_file_name(method, path, query, body)), "w", encoding="utf-8") as file:
            json.dump(value, file, indent=2, sort_keys=True)
            file.write("\n")
    for path, data in binary_responses():
        with open(os.path.join(directory, response_file_name("GET", path, binary=True)), "wb") as file:
            file.write(data)
    return directory


if __name__ == "__main__":
    write_responses(sys.argv[1] if len(sys.argv) > 1 else FIXTURE_DIRECTORY)
