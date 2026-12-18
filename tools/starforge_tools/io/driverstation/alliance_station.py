ALLIANCE_STATIONS = {"red1": 0, "red2": 1, "red3": 2, "blue1": 3, "blue2": 4, "blue3": 5}
DEFAULT_ALLIANCE_STATION = "blue1"


def alliance_station_byte(name: str) -> int:
    key = name.strip().lower()
    if key not in ALLIANCE_STATIONS:
        raise ValueError(f"unknown alliance station {name!r}; use one of {', '.join(ALLIANCE_STATIONS)}")
    return ALLIANCE_STATIONS[key]
