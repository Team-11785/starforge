import os
from dataclasses import dataclass

ACCESS_KEY_VARIABLE = "ONSHAPE_ACCESS_KEY"
SECRET_KEY_VARIABLE = "ONSHAPE_SECRET_KEY"


@dataclass(frozen=True, repr=False)
class OnshapeCredentials:
    """API keys from the environment; never logged or written to disk."""

    access_key: str
    secret_key: str

    @classmethod
    def from_environment(cls, environment=os.environ):
        access_key = environment.get(ACCESS_KEY_VARIABLE, "")
        secret_key = environment.get(SECRET_KEY_VARIABLE, "")
        if not access_key or not secret_key:
            raise ValueError(f"set {ACCESS_KEY_VARIABLE} and {SECRET_KEY_VARIABLE} "
                             "(Onshape developer portal → API keys), or use --offline DIR")
        return cls(access_key, secret_key)

    def __repr__(self):
        return "OnshapeCredentials(<hidden>)"
