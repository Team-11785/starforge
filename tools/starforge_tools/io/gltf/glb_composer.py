import copy

from starforge_tools.io.gltf.glb_file import ALIGNMENT, read_model, write_glb

GENERATOR = "starforge cad"
TEXTURE_SLOTS = ("baseColorTexture", "metallicRoughnessTexture")
MATERIAL_TEXTURE_SLOTS = ("normalTexture", "occlusionTexture", "emissiveTexture")
MERGED_ARRAYS = ("accessors", "bufferViews", "meshes", "materials", "textures", "images", "samplers")


def column_major(matrix):
    return [float(value) for value in matrix.T.flatten()]


class GlbComposer:
    """Builds one GLB from several glTF models, each placed under a node with a 4x4 transform.
    A model added twice shares its meshes; only its nodes are copied."""

    def __init__(self):
        self.document = {"asset": {"version": "2.0", "generator": GENERATOR}, "scene": 0,
                         "scenes": [{"nodes": []}], "nodes": []}
        self.binary = bytearray()
        self.imported = {}

    def _offsets(self):
        return {name: len(self.document.get(name, [])) for name in MERGED_ARRAYS}

    def _append_binary(self, binary):
        self.binary.extend(b"\0" * (-len(self.binary) % ALIGNMENT))
        start = len(self.binary)
        self.binary.extend(binary)
        return start

    def _shift_buffer_views(self, views, binary_start):
        for view in views:
            view["buffer"] = 0
            view["byteOffset"] = view.get("byteOffset", 0) + binary_start

    def _shift_accessors(self, accessors, offsets):
        for accessor in accessors:
            if "bufferView" in accessor:
                accessor["bufferView"] += offsets["bufferViews"]

    def _shift_meshes(self, meshes, offsets):
        for mesh in meshes:
            for primitive in mesh.get("primitives", []):
                primitive["attributes"] = {name: index + offsets["accessors"]
                                           for name, index in primitive["attributes"].items()}
                for key, array in (("indices", "accessors"), ("material", "materials")):
                    if key in primitive:
                        primitive[key] += offsets[array]
                primitive.pop("targets", None)

    def _shift_texture_reference(self, holder, slot, offsets):
        if slot in holder:
            holder[slot]["index"] += offsets["textures"]

    def _shift_materials(self, materials, offsets):
        for material in materials:
            for slot in TEXTURE_SLOTS:
                self._shift_texture_reference(material.get("pbrMetallicRoughness", {}), slot, offsets)
            for slot in MATERIAL_TEXTURE_SLOTS:
                self._shift_texture_reference(material, slot, offsets)

    def _shift_textures_and_images(self, document, offsets):
        for texture in document.get("textures", []):
            for key, array in (("source", "images"), ("sampler", "samplers")):
                if key in texture:
                    texture[key] += offsets[array]
        for image in document.get("images", []):
            if "bufferView" in image:
                image["bufferView"] += offsets["bufferViews"]

    def _import(self, data):
        document, binary = read_model(data)
        document = copy.deepcopy(document)
        offsets = self._offsets()
        self._shift_buffer_views(document.get("bufferViews", []), self._append_binary(binary))
        self._shift_accessors(document.get("accessors", []), offsets)
        self._shift_meshes(document.get("meshes", []), offsets)
        self._shift_materials(document.get("materials", []), offsets)
        self._shift_textures_and_images(document, offsets)
        for name in MERGED_ARRAYS:
            self.document.setdefault(name, []).extend(document.get(name, []))
        return document, offsets

    def _copy_node(self, nodes, index, offsets):
        node = {key: value for key, value in nodes[index].items() if key not in ("children", "mesh", "skin", "camera")}
        if "mesh" in nodes[index]:
            node["mesh"] = nodes[index]["mesh"] + offsets["meshes"]
        children = [self._copy_node(nodes, child, offsets) for child in nodes[index].get("children", [])]
        if children:
            node["children"] = children
        self.document["nodes"].append(node)
        return len(self.document["nodes"]) - 1

    def _scene_roots(self, document):
        if document.get("scenes"):
            return document["scenes"][document.get("scene", 0)].get("nodes", [])
        return list(range(len(document.get("nodes", []))))

    def add_instance(self, data, transform, name):
        if data not in self.imported:
            self.imported[data] = self._import(data)
        document, offsets = self.imported[data]
        roots = [self._copy_node(document.get("nodes", []), root, offsets) for root in self._scene_roots(document)]
        self.document["nodes"].append({"name": name, "matrix": column_major(transform), "children": roots})
        self.document["scenes"][0]["nodes"].append(len(self.document["nodes"]) - 1)

    def to_bytes(self):
        document = {key: value for key, value in self.document.items() if value != []}
        document.setdefault("scenes", [{"nodes": []}])
        if self.binary:
            document["buffers"] = [{"byteLength": len(self.binary)}]
        return write_glb(document, self.binary)
