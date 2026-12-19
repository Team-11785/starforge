ORIGIN = [0.0, 0.0, 0.0]


def zeroed_component():
    """Models are exported in the robot frame at the CAD pose, so every component is zeroed at
    the origin; the logged pose moves it from there."""
    return {"zeroedRotations": [], "zeroedPosition": list(ORIGIN)}


def advantage_scope_config(robot_name, source_url, component_count):
    """AdvantageScope's robot `config.json`. `rotations` and `position` stay empty until the model
    has been looked at in AdvantageScope."""
    return {"name": robot_name, "sourceUrl": source_url, "rotations": [], "position": list(ORIGIN), "cameras": [],
            "components": [zeroed_component() for _ in range(component_count)]}
