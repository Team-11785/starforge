import json
import os

from starforge_tools.io.onshape.onshape_api import OnshapeApi
from starforge_tools.io.onshape.response_file_name import response_file_name


class OfflineOnshapeApi(OnshapeApi):
    """Replays responses saved by `--save-responses` (or written by tests) from a folder."""

    def __init__(self, directory):
        self.directory = directory

    def _path(self, method, path, query, body=None, binary=False):
        file_path = os.path.join(self.directory, response_file_name(method, path, query, body, binary))
        if not os.path.exists(file_path):
            raise FileNotFoundError(f"no saved response for {method} {path} ({file_path})")
        return file_path

    def _read_json(self, file_path):
        with open(file_path, encoding="utf-8") as file:
            return json.load(file)

    def get_json(self, path, query=None):
        return self._read_json(self._path("GET", path, query))

    def post_json(self, path, body, query=None):
        return self._read_json(self._path("POST", path, query, body))

    def get_bytes(self, path, query=None):
        with open(self._path("GET", path, query, binary=True), "rb") as file:
            return file.read()
