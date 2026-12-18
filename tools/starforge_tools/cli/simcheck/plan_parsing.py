from starforge_tools.io.driverstation.chooser_selection import DEFAULT_CHOOSER_KEY, ChooserSelection
from starforge_tools.io.driverstation.ds_mode import DsMode
from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.joystick_state import JoystickState
from starforge_tools.io.driverstation.plan_step import IDLE_JOYSTICK, PlanStep
from starforge_tools.io.driverstation.xbox_layout import axis_index, button_number

BUTTONS_FIELD = "buttons"
TIMELINE_STEP_SEPARATOR = ","
TIMELINE_FIELD_SEPARATOR = ":"
TIMELINE_PLAN_NAME = "timeline"


def parse_joystick(table: dict) -> JoystickState:
    """{left_y = -0.8, right_x = 0.5, buttons = ["b"]}: Xbox axis names and button names."""
    if not table:
        return IDLE_JOYSTICK
    axes = {axis_index(name): float(value) for name, value in table.items() if name != BUTTONS_FIELD}
    buttons = tuple(button_number(name) for name in table.get(BUTTONS_FIELD, ()))
    return JoystickState(axes, buttons)


def parse_step(table: dict) -> PlanStep:
    return PlanStep(
        float(table["seconds"]),
        DsMode.named(table["mode"]),
        parse_joystick(table.get("driver", {})),
        parse_joystick(table.get("operator", {})),
    )


def parse_chooser(value):
    if value is None:
        return None
    if isinstance(value, str):
        return ChooserSelection(value)
    return ChooserSelection(value["option"], value.get("key", DEFAULT_CHOOSER_KEY))


def parse_plan(name: str, table: dict) -> DsPlan:
    steps = tuple(parse_step(step) for step in table["steps"])
    if not steps:
        raise ValueError(f"plan {name!r} has no steps")
    return DsPlan(name, steps, parse_chooser(table.get("chooser")))


def parse_timeline(text: str) -> DsPlan:
    """"disabled:2,auto:15,disabled:1": modes and seconds, no controller input."""
    steps = []
    for item in text.split(TIMELINE_STEP_SEPARATOR):
        mode, _, seconds = item.partition(TIMELINE_FIELD_SEPARATOR)
        steps.append(PlanStep(float(seconds), DsMode.named(mode)))
    return DsPlan(TIMELINE_PLAN_NAME, tuple(steps))
