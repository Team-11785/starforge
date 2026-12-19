import math

from starforge_tools.cli.markdown_table_renderer import MarkdownTableRenderer

MECHANISM_HEADERS = ("Mechanism", "Kind", "Mount", "Moving mass kg", "MOI kg·m² / travel m", "Limits", "Gear")
COMPONENT_HEADERS = ("Index", "Model file", "Component", "Joint", "ComponentPoseLayout source")
NONE_TEXT = "none"
MISSING = "-"


def number_text(value):
    return MISSING if value is None or (isinstance(value, float) and math.isnan(value)) else f"{value:.4g}"


def constants_of(mechanism):
    return {constant.name: constant.value for constant in mechanism.constants}


def limits_text(mechanism):
    limited = [joint for joint in mechanism.joints if joint.limits is not None]
    if len(limited) < len(mechanism.joints):
        return "unlimited"
    return ", ".join(f"{number_text(joint.limits.minimum)}..{number_text(joint.limits.maximum)}" for joint in limited)


def mechanism_row(mechanism):
    values = constants_of(mechanism)
    mass = values.get("MASS_KG", values.get("MOVING_MASS_KG"))
    size = values.get("MOMENT_OF_INERTIA_KG_METERS_SQUARED", values.get("TRAVEL_METERS"))
    mount = mechanism.mount.value + (f" ({mechanism.mount_parent})" if mechanism.mount_parent else "")
    return (mechanism.name, mechanism.kind.value, mount, number_text(mass), number_text(size), limits_text(mechanism),
            number_text(values.get("GEAR_REDUCTION")) if "GEAR_REDUCTION" in values else "TODO")


def component_row(component):
    return (str(component.index), f"model_{component.index}.glb", component.label, component.joint.name,
            f"`{component.pose_source}`")


def todo_lines(mechanisms):
    return [f"- {mechanism.name}: " + ", ".join(constant.name for constant in mechanism.constants if constant.is_todo)
            for mechanism in mechanisms]


def bullet_lines(items):
    return [f"- {item}" for item in items] or [f"- {NONE_TEXT}"]


def cad_report_text(analysis):
    """The Markdown report: what was found, what is still TODO, and warnings."""
    table = MarkdownTableRenderer()
    source = analysis.source
    lines = [f"# CAD report: {source.document_name} / {source.element_name}", "",
             f"Source: <{source.url}>, microversion `{source.microversion}`.", "",
             "## Mechanisms", "", table.render(MECHANISM_HEADERS, [mechanism_row(m) for m in analysis.mechanisms]), "",
             "## AdvantageScope components", "", "`model.glb` is the robot base (everything that does not move).", "",
             table.render(COMPONENT_HEADERS, [component_row(c) for c in analysis.components]), "",
             "## TODO (not in the CAD)", ""]
    lines += todo_lines(analysis.mechanisms) or bullet_lines([])
    lines += ["", "## Warnings", ""] + bullet_lines(analysis.warnings) + [""]
    return "\n".join(lines)
