ALLIANCE_STATIONS = ("red1", "red2", "red3", "blue1", "blue2", "blue3")
DEFAULT_ALLIANCE_STATION = "blue1"


def alliance_station_name(name: str) -> str:
    key = name.strip().lower()
    if key not in ALLIANCE_STATIONS:
        raise ValueError(f"unknown alliance station {name!r}; use one of {', '.join(ALLIANCE_STATIONS)}")
    return key
