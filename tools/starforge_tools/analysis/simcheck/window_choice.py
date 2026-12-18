from starforge_tools.analysis.simcheck.auto_window import longest_auto_window, whole_log_window
from starforge_tools.analysis.simcheck.log_window import LogWindow

AUTO_WINDOW = "auto"
LOG_WINDOW = "log"
WINDOW_BUILDERS = {AUTO_WINDOW: longest_auto_window, LOG_WINDOW: whole_log_window}


def window_named(log: dict, name: str) -> LogWindow:
    if name not in WINDOW_BUILDERS:
        raise ValueError(f"unknown window {name!r}; use one of {', '.join(WINDOW_BUILDERS)}")
    return WINDOW_BUILDERS[name](log)
