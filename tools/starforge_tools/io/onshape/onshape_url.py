import re
from dataclasses import dataclass
from urllib.parse import urlparse

DOCUMENT_PATH = re.compile(r"^/documents/(?P<did>\w+)/(?P<wvm>[wvm])/(?P<wvmid>\w+)/e/(?P<eid>\w+)/?$")
DEFAULT_BASE_URL = "https://cad.onshape.com"


@dataclass(frozen=True)
class OnshapeUrl:
    """An element address: document, workspace/version/microversion, element."""

    document_id: str
    wvm: str
    wvm_id: str
    element_id: str
    base_url: str = DEFAULT_BASE_URL

    @classmethod
    def parse(cls, text):
        parsed = urlparse(text)
        match = DOCUMENT_PATH.match(parsed.path)
        if not match:
            raise ValueError(f"not an Onshape element URL (…/documents/DID/w/WID/e/EID): {text}")
        return cls(match["did"], match["wvm"], match["wvmid"], match["eid"], f"{parsed.scheme}://{parsed.netloc}")

    @property
    def element_path(self):
        return f"d/{self.document_id}/{self.wvm}/{self.wvm_id}/e/{self.element_id}"

    @property
    def text(self):
        return f"{self.base_url}/documents/{self.document_id}/{self.wvm}/{self.wvm_id}/e/{self.element_id}"
