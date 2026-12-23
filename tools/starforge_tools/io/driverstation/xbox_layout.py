XBOX_AXES = {"left_x": 0, "left_y": 1, "right_x": 2, "right_y": 3, "left_trigger": 4, "right_trigger": 5}
XBOX_BUTTONS = {
    "a": 0,
    "b": 1,
    "x": 2,
    "y": 3,
    "view": 4,
    "xbox": 5,
    "menu": 6,
    "left_stick": 7,
    "right_stick": 8,
    "left_bumper": 9,
    "right_bumper": 10,
    "dpad_up": 11,
    "dpad_down": 12,
    "dpad_left": 13,
    "dpad_right": 14,
}
"""The 2027 numbers, from WPILib's XboxController: the axes and buttons both moved from 2026."""
XBOX_AXIS_COUNT = len(XBOX_AXES)
XBOX_BUTTON_COUNT = len(XBOX_BUTTONS)


def axis_index(name: str) -> int:
    return lookup(XBOX_AXES, name, "axis")


def button_index(name: str) -> int:
    return lookup(XBOX_BUTTONS, name, "button")


def lookup(table: dict, name: str, what: str) -> int:
    key = name.strip().lower()
    if key not in table:
        raise ValueError(f"unknown Xbox {what} {name!r}; use one of {', '.join(table)}")
    return table[key]
