from urllib.parse import quote

API = "/api/v6"
GLTF_FORMAT = "GLTF"
ASSEMBLY_QUERY = {
    "includeMateFeatures": "true",
    "includeMateConnectors": "true",
    "includeNonSolids": "false",
    "excludeSuppressed": "true",
}


def with_configuration(query, configuration):
    return {**query, "configuration": configuration} if configuration else query


class OnshapeClient:
    """The Onshape REST endpoints `starforge cad` uses, over any `OnshapeApi` strategy."""

    def __init__(self, api):
        self.api = api

    def document(self, url):
        return self.api.get_json(f"{API}/documents/{url.document_id}")

    def elements(self, url):
        path = f"{API}/documents/d/{url.document_id}/{url.wvm}/{url.wvm_id}/elements"
        return self.api.get_json(path, {"elementId": url.element_id})

    def assembly_definition(self, url):
        return self.api.get_json(f"{API}/assemblies/{url.element_path}", dict(ASSEMBLY_QUERY))

    def assembly_features(self, url):
        return self.api.get_json(f"{API}/assemblies/{url.element_path}/features")

    def configuration(self, url):
        return self.api.get_json(f"{API}/elements/{url.element_path}/configuration")

    def part_mass_properties(self, part):
        path = (f"{API}/parts/d/{part.document_id}/m/{part.microversion}/e/{part.element_id}"
                f"/partid/{quote(part.part_id, safe='')}/massproperties")
        return self.api.get_json(path, with_configuration({"useMassPropertyOverrides": "true"}, part.configuration))

    def start_part_translation(self, part, workspace_or_version, wv_id):
        path = f"{API}/partstudios/d/{part.document_id}/{workspace_or_version}/{wv_id}/e/{part.element_id}/translations"
        body = {"formatName": GLTF_FORMAT, "storeInDocument": False, "partIds": part.part_id}
        if part.configuration:
            body["configuration"] = part.configuration
        return self.api.post_json(path, body)

    def translation(self, translation_id):
        return self.api.get_json(f"{API}/translations/{translation_id}")

    def external_data(self, document_id, data_id):
        return self.api.get_bytes(f"{API}/documents/d/{document_id}/externaldata/{data_id}")
