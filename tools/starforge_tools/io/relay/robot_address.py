SIM_HOST = "localhost"
NT4_PORT = 5810
TEAM_DIGITS_SPLIT = 100
MAX_TEAM = 25599


def robot_host(team: int) -> str:
    """The roboRIO's static address on the field network, 10.TE.AM.2."""
    if not 0 < team <= MAX_TEAM:
        raise ValueError(f"not an FRC team number: {team}")
    return f"10.{team // TEAM_DIGITS_SPLIT}.{team % TEAM_DIGITS_SPLIT}.2"
