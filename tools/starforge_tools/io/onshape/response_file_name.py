import hashlib
import json
import re
from urllib.parse import urlencode

UNSAFE_CHARACTERS = re.compile(r"[^A-Za-z0-9]+")
DIGEST_LENGTH = 10


def canonical_query(query):
    return urlencode(sorted((query or {}).items()))


def request_digest(query, body):
    canonical = canonical_query(query) + "|" + (json.dumps(body, sort_keys=True) if body is not None else "")
    return hashlib.sha1(canonical.encode("utf-8")).hexdigest()[:DIGEST_LENGTH]


def response_file_name(method, path, query=None, body=None, binary=False):
    """The file a saved response lives in: readable path plus a digest of query and body."""
    stem = UNSAFE_CHARACTERS.sub("_", path.strip("/"))
    extension = "bin" if binary else "json"
    return f"{method.lower()}_{stem}_{request_digest(query, body)}.{extension}"
