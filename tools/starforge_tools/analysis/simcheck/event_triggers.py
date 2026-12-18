FIRST_TRUE = "first_true"
FIRST_CHANGE = "first_change"


def first_true_time(series: list, start_us: int, end_us: int):
    return next((t for t, value in series if start_us <= t <= end_us and value), None)


def first_change_time(series: list, start_us: int, end_us: int):
    initial = series[0][1]
    return next((t for t, value in series if start_us <= t <= end_us and value != initial), None)


EVENT_TRIGGERS = {FIRST_TRUE: first_true_time, FIRST_CHANGE: first_change_time}


def trigger_named(name: str):
    if name not in EVENT_TRIGGERS:
        raise ValueError(f"unknown event {name!r}; use one of {', '.join(EVENT_TRIGGERS)}")
    return EVENT_TRIGGERS[name]
