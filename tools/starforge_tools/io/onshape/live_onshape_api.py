import json
import urllib.error
import urllib.request
from urllib.parse import urlencode, urljoin, urlparse

from starforge_tools.io.onshape.onshape_api import OnshapeApi

JSON_CONTENT_TYPE = "application/json"
JSON_ACCEPT = "application/json;charset=UTF-8; qs=0.09"
BINARY_ACCEPT = "*/*"
REDIRECT_CODES = (301, 302, 303, 307, 308)
MAX_REDIRECTS = 5
TIMEOUT_S = 60


class NoRedirect(urllib.request.HTTPRedirectHandler):
    """Onshape redirects need a fresh signature for the new URL, so redirects are followed by hand."""

    def redirect_request(self, request, fp, code, message, headers, new_url):
        return None


class LiveOnshapeApi(OnshapeApi):
    """Signed HTTPS requests to the Onshape REST API."""

    def __init__(self, signer, base_url):
        self.signer = signer
        self.base_url = base_url
        self.opener = urllib.request.build_opener(NoRedirect)

    def _request(self, method, url, body, accept):
        for _ in range(MAX_REDIRECTS):
            parsed = urlparse(url)
            headers = self.signer.headers(method, parsed.path, parsed.query, JSON_CONTENT_TYPE)
            headers["Accept"] = accept
            request = urllib.request.Request(url, data=body, headers=headers, method=method)
            try:
                with self.opener.open(request, timeout=TIMEOUT_S) as response:
                    return response.read()
            except urllib.error.HTTPError as error:
                if error.code not in REDIRECT_CODES:
                    raise OSError(f"Onshape {method} {parsed.path}: HTTP {error.code} {error.reason}") from error
                url = urljoin(url, error.headers["Location"])
        raise OSError(f"Onshape {method}: too many redirects")

    def _url(self, path, query):
        return self.base_url + path + (("?" + urlencode(query)) if query else "")

    def get_json(self, path, query=None):
        return json.loads(self._request("GET", self._url(path, query), None, JSON_ACCEPT))

    def post_json(self, path, body, query=None):
        data = json.dumps(body).encode("utf-8")
        return json.loads(self._request("POST", self._url(path, query), data, JSON_ACCEPT))

    def get_bytes(self, path, query=None):
        return self._request("GET", self._url(path, query), None, BINARY_ACCEPT)
