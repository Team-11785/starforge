"""The messages of WPILib's HAL WebSocket API (halsim_ws_server) a Driver Station needs."""
import json
from typing import Optional

from starforge_tools.io.driverstation.joystick_state import JoystickState
from starforge_tools.io.driverstation.op_mode import NO_OP_MODE_ID, OpMode
from starforge_tools.io.driverstation.plan_step import PlanStep
from starforge_tools.io.driverstation.xbox_layout import XBOX_AXIS_COUNT, XBOX_BUTTON_COUNT

DRIVER_STATION_TYPE = "DriverStation"
JOYSTICK_TYPE = "Joystick"
OP_MODES_KEY = "<opModes"
POV_CENTERED = 0


def hal_message(kind: str, device: str, data: dict) -> str:
    return json.dumps({"type": kind, "device": device, "data": data})


def joystick_message(port: int, joystick: JoystickState) -> str:
    return hal_message(JOYSTICK_TYPE, str(port), {
        ">axes": [joystick.axes.get(index, 0.0) for index in range(XBOX_AXIS_COUNT)],
        ">buttons": [index in joystick.buttons for index in range(XBOX_BUTTON_COUNT)],
        ">povs": [POV_CENTERED],
    })


def op_mode_id(step: PlanStep, op_mode: Optional[OpMode]) -> str:
    """The picked OpMode only counts in its own robot mode."""
    if op_mode is None or op_mode.robot_mode != step.mode.robot_mode:
        return NO_OP_MODE_ID
    return op_mode.id


def driver_station_message(step: PlanStep, station: str, op_mode: Optional[OpMode]) -> str:
    """The new_data flag makes the robot program take this and the joystick messages before it."""
    return hal_message(DRIVER_STATION_TYPE, "", {
        ">ds": True,
        ">station": station,
        ">robotMode": step.mode.robot_mode,
        ">opMode": op_mode_id(step, op_mode),
        ">enabled": step.mode.enabled,
        ">new_data": True,
    })


def step_messages(step: PlanStep, station: str, op_mode: Optional[OpMode]) -> list:
    joysticks = [joystick_message(port, joystick) for port, joystick in enumerate(step.joysticks)]
    return joysticks + [driver_station_message(step, station, op_mode)]


def listed_op_modes(text: str) -> Optional[tuple]:
    """The OpModes in a message from the robot, or None when it is about something else."""
    message = json.loads(text)
    options = message.get("data", {}).get(OP_MODES_KEY)
    if message.get("type") != DRIVER_STATION_TYPE or options is None:
        return None
    return tuple(OpMode(option["id"], option["name"], option["robotMode"]) for option in options)
