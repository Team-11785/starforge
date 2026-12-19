from starforge_tools.io.gltf.glb_composer import GlbComposer
from starforge_tools.io.onshape.translation_poller import TranslationPoller

WORKSPACE = "w"
VERSION = "v"


class PartModelExporter:
    """Exports each distinct part once as glTF (translation: start, poll, download) and composes
    one GLB per group of occurrences, each part placed at its assembly transform."""

    def __init__(self, client, url, poller=None):
        self.client = client
        self.url = url
        self.poller = poller or TranslationPoller(client)
        self.downloads = {}

    def _source_of(self, part):
        if part.version_id:
            return VERSION, part.version_id
        if part.document_id == self.url.document_id and self.url.wvm == WORKSPACE:
            return WORKSPACE, self.url.wvm_id
        if part.document_id == self.url.document_id and self.url.wvm == VERSION:
            return VERSION, self.url.wvm_id
        raise ValueError(f"part {part.part_id} comes from document {part.document_id} without a version")

    def part_model(self, part):
        if part not in self.downloads:
            started = self.client.start_part_translation(part, *self._source_of(part))
            done = self.poller.wait(started)
            self.downloads[part] = self.client.external_data(part.document_id, done["resultExternalDataIds"][0])
        return self.downloads[part]

    def group_model(self, occurrences):
        composer = GlbComposer()
        for occurrence in occurrences:
            composer.add_instance(self.part_model(occurrence.part), occurrence.transform, occurrence.name)
        return composer.to_bytes()
