from abc import ABC, abstractmethod


class OnshapeApi(ABC):
    """Strategy: where Onshape responses come from (the live REST API or saved files)."""

    @abstractmethod
    def get_json(self, path, query=None):
        """GETs `path` (starting /api/...) and returns the decoded JSON."""

    @abstractmethod
    def post_json(self, path, body, query=None):
        """POSTs a JSON body and returns the decoded JSON."""

    @abstractmethod
    def get_bytes(self, path, query=None):
        """GETs a binary download."""
