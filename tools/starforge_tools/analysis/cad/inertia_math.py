import numpy as np

from starforge_tools.io.cad.mass_properties import MassProperties


def placed(properties, transform):
    """Mass properties moved from a part's frame into the assembly by a 4x4 transform."""
    rotation = transform[:3, :3]
    center = rotation @ properties.center_of_mass + transform[:3, 3]
    return MassProperties(properties.mass_kg, center, rotation @ properties.inertia @ rotation.T, properties.has_mass)


def offset_inertia(mass_kg, offset):
    """Parallel-axis term: the inertia of a point mass at `offset` from the reference point."""
    return mass_kg * (np.dot(offset, offset) * np.eye(3) - np.outer(offset, offset))


def combined(properties_list):
    """One body from several, inertia about the combined center of mass."""
    total = sum(properties.mass_kg for properties in properties_list)
    if total <= 0:
        return MassProperties.zero()
    center = sum(properties.mass_kg * properties.center_of_mass for properties in properties_list) / total
    inertia = sum(properties.inertia + offset_inertia(properties.mass_kg, properties.center_of_mass - center)
                  for properties in properties_list)
    return MassProperties(total, center, inertia)


def unit(vector):
    return np.asarray(vector, dtype=float) / np.linalg.norm(vector)


def perpendicular_offset(point, origin, axis):
    offset = np.asarray(point, dtype=float) - origin
    return offset - np.dot(offset, axis) * axis


def moment_about_axis(properties, origin, axis):
    """Moment of inertia about the line through `origin` along `axis` (parallel-axis theorem)."""
    direction = unit(axis)
    distance = perpendicular_offset(properties.center_of_mass, origin, direction)
    return float(direction @ properties.inertia @ direction + properties.mass_kg * np.dot(distance, distance))
