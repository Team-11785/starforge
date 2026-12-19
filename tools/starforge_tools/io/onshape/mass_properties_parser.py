import numpy as np

from starforge_tools.io.cad.mass_properties import MassProperties

VECTOR_SIZE = 3
TENSOR_SIZE = 9


def body_of(response, part_id):
    bodies = response.get("bodies", {})
    if part_id in bodies:
        return bodies[part_id]
    return next(iter(bodies.values()), None)


def parse_mass_properties(response, part_id):
    """Onshape lists [nominal, min, max] values; the nominal ones come first. Inertia is about the
    center of mass, in the part's frame."""
    body = body_of(response, part_id)
    if body is None or not body.get("hasMass", True) or not body.get("mass") or body["mass"][0] <= 0:
        return MassProperties.zero()
    center = np.array(body["centroid"][:VECTOR_SIZE], dtype=float)
    inertia = np.array(body["inertia"][:TENSOR_SIZE], dtype=float).reshape(3, 3)
    return MassProperties(float(body["mass"][0]), center, inertia)
