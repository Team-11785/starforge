from starforge_tools.io.cad.cad_snapshot import CadSnapshot
from starforge_tools.io.cad.cad_source import CadSource
from starforge_tools.io.onshape.assembly_parser import AssemblyParser
from starforge_tools.io.onshape.configuration_parser import configuration_numbers
from starforge_tools.io.onshape.mass_properties_parser import parse_mass_properties
from starforge_tools.io.onshape.mate_limit_parser import features_by_id

ASSEMBLY_ELEMENT = "ASSEMBLY"


class CadFetcher:
    """Facade: reads one Onshape assembly into a `CadSnapshot` through an `OnshapeClient`."""

    def __init__(self, client):
        self.client = client

    def _element_name(self, url):
        elements = self.client.elements(url)
        element = next((item for item in elements if item.get("id") == url.element_id), None)
        if element is None:
            raise ValueError(f"element {url.element_id} not found in document {url.document_id}")
        if element.get("elementType") != ASSEMBLY_ELEMENT:
            raise ValueError(f"element '{element.get('name')}' is a {element.get('elementType')}, not an assembly")
        return element.get("name", "")

    def _masses(self, occurrences):
        parts = {occurrence.part for occurrence in occurrences}
        return {part: parse_mass_properties(self.client.part_mass_properties(part), part.part_id)
                for part in sorted(parts, key=repr)}

    def fetch(self, url):
        document_name = self.client.document(url).get("name", "")
        element_name = self._element_name(url)
        definition = self.client.assembly_definition(url)
        parser = AssemblyParser(definition, features_by_id(self.client.assembly_features(url)))
        occurrences = parser.occurrences()
        source = CadSource(url.text, document_name, element_name,
                           definition["rootAssembly"].get("documentMicroversion", ""))
        return CadSnapshot(source, occurrences, parser.mates(), self._masses(occurrences),
                           configuration_numbers(self.client.configuration(url)), tuple(parser.notes))
