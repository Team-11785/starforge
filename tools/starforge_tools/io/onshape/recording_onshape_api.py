import json
import os

from starforge_tools.io.onshape.onshape_api import OnshapeApi
from starforge_tools.io.onshape.response_file_name import response_file_name

JSON_INDENT = 2


class RecordingOnshapeApi(OnshapeApi):
    """Decorator: passes requests on and saves each response where `OfflineOnshapeApi` finds it."""

    def __init__(self, inner, directory):
        self.inner = inner
        self.directory = directory
        os.makedirs(directory, exist_ok=True)

    def _save_json(self, name, value):
        with open(os.path.join(self.directory, name), "w", encoding="utf-8") as file:
            json.dump(value, file, indent=JSON_INDENT, sort_keys=True)
            file.write("\n")
        return value

    def get_json(self, path, query=None):
        return self._save_json(response_file_name("GET", path, query), self.inner.get_json(path, query))

    def post_json(self, path, body, query=None):
        name = response_file_name("POST", path, query, body)
        return self._save_json(name, self.inner.post_json(path, body, query))

    def get_bytes(self, path, query=None):
        data = self.inner.get_bytes(path, query)
        with open(os.path.join(self.directory, response_file_name("GET", path, query, binary=True)), "wb") as file:
            file.write(data)
        return data
