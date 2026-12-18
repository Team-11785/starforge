XBOX_AXES = {"left_x": 0, "left_y": 1, "left_trigger": 2, "right_trigger": 3, "right_x": 4, "right_y": 5}
XBOX_BUTTONS = {
    "a": 1,
    "b": 2,
    "x": 3,
    "y": 4,
    "left_bumper": 5,
    "right_bumper": 6,
    "back": 7,
    "start": 8,
    "left_stick": 9,
    "right_stick": 10,
}
XBOX_AXIS_COUNT = len(XBOX_AXES)
XBOX_BUTTON_COUNT = len(XBOX_BUTTONS)


def axis_index(name: str) -> int:
    return lookup(XBOX_AXES, name, "axis")


def button_number(name: str) -> int:
    return lookup(XBOX_BUTTONS, name, "button")


def lookup(table: dict, name: str, what: str) -> int:
    key = name.strip().lower()
    if key not in table:
        raise ValueError(f"unknown Xbox {what} {name!r}; use one of {', '.join(table)}")
    return table[key]
