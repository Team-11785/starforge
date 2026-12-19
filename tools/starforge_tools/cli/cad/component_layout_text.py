INDENT = "    "


def component_layout_text(components):
    """The `ComponentPoseLayout` call for robot code, arguments in the order of `config.json`."""
    arguments = ",\n".join(f"{INDENT}{component.pose_source}" for component in components)
    return f"new ComponentPoseLayout(\n{arguments})" if components else "new ComponentPoseLayout()"
