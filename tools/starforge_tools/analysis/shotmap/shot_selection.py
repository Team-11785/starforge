def is_moving(shot, max_robot_speed):
    return shot.robot_speed is not None and shot.robot_speed > max_robot_speed


def split_by_robot_speed(shots, max_robot_speed):
    """Returns (still, moving); a shot without a logged robot speed counts as still."""
    still = [shot for shot in shots if not is_moving(shot, max_robot_speed)]
    moving = [shot for shot in shots if is_moving(shot, max_robot_speed)]
    return still, moving
