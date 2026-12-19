import base64
import hashlib
import hmac
import secrets
import string
from email.utils import formatdate

NONCE_LENGTH = 25
NONCE_ALPHABET = string.ascii_letters + string.digits
SIGNATURE_METHOD = "HmacSHA256"


def new_nonce():
    return "".join(secrets.choice(NONCE_ALPHABET) for _ in range(NONCE_LENGTH))


def http_date():
    return formatdate(usegmt=True)


def string_to_sign(method, nonce, date, content_type, path, query):
    """Onshape's HMAC input: six fields, each followed by a newline, all lowercase."""
    return f"{method}\n{nonce}\n{date}\n{content_type}\n{path}\n{query}\n".lower()


class RequestSigner:
    """Signs Onshape API requests with an access/secret key pair (HMAC-SHA256)."""

    def __init__(self, credentials, nonce_source=new_nonce, date_source=http_date):
        self.credentials = credentials
        self.nonce_source = nonce_source
        self.date_source = date_source

    def signature(self, method, nonce, date, content_type, path, query):
        message = string_to_sign(method, nonce, date, content_type, path, query).encode("utf-8")
        digest = hmac.new(self.credentials.secret_key.encode("utf-8"), message, hashlib.sha256).digest()
        return base64.b64encode(digest).decode("ascii")

    def headers(self, method, path, query, content_type):
        nonce = self.nonce_source()
        date = self.date_source()
        signature = self.signature(method, nonce, date, content_type, path, query)
        return {
            "Date": date,
            "On-Nonce": nonce,
            "Content-Type": content_type,
            "Authorization": f"On {self.credentials.access_key}:{SIGNATURE_METHOD}:{signature}",
        }
