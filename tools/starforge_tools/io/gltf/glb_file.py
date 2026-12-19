import base64
import json
import struct

MAGIC = b"glTF"
VERSION = 2
JSON_CHUNK = 0x4E4F534A
BIN_CHUNK = 0x004E4942
HEADER = struct.Struct("<4sII")
CHUNK_HEADER = struct.Struct("<II")
ALIGNMENT = 4
DATA_URI_MARKER = ";base64,"


def padded(data, pad_byte):
    return data + pad_byte * (-len(data) % ALIGNMENT)


def write_glb(document, binary):
    json_bytes = padded(json.dumps(document, separators=(",", ":")).encode("utf-8"), b" ")
    chunks = CHUNK_HEADER.pack(len(json_bytes), JSON_CHUNK) + json_bytes
    if binary:
        binary_bytes = padded(bytes(binary), b"\0")
        chunks += CHUNK_HEADER.pack(len(binary_bytes), BIN_CHUNK) + binary_bytes
    return HEADER.pack(MAGIC, VERSION, HEADER.size + len(chunks)) + chunks


def read_glb_chunks(data):
    magic, _, length = HEADER.unpack_from(data, 0)
    if magic != MAGIC:
        raise ValueError("not a GLB file")
    offset, document, binary = HEADER.size, None, b""
    while offset < length:
        chunk_length, chunk_type = CHUNK_HEADER.unpack_from(data, offset)
        chunk = data[offset + CHUNK_HEADER.size:offset + CHUNK_HEADER.size + chunk_length]
        if chunk_type == JSON_CHUNK:
            document = json.loads(chunk.decode("utf-8"))
        elif chunk_type == BIN_CHUNK:
            binary = bytes(chunk)
        offset += CHUNK_HEADER.size + chunk_length
    return document, binary


def read_embedded_gltf(data):
    """A .gltf JSON whose single buffer is a base64 data URI, as (document, binary)."""
    document = json.loads(data.decode("utf-8"))
    buffers = document.get("buffers", [])
    if len(buffers) > 1:
        raise ValueError("glTF with more than one buffer is not supported")
    binary = base64.b64decode(buffers[0]["uri"].split(DATA_URI_MARKER, 1)[1]) if buffers else b""
    return document, binary


def read_model(data):
    """GLB or embedded glTF bytes as (document, binary)."""
    return read_glb_chunks(data) if data[:len(MAGIC)] == MAGIC else read_embedded_gltf(data)
