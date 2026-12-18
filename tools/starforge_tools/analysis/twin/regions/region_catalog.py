from starforge_tools.analysis.twin.regions.arm_angle_zones import ArmAngleZones
from starforge_tools.analysis.twin.regions.direction_split import DirectionSplit
from starforge_tools.analysis.twin.regions.motion_phase import MotionPhase
from starforge_tools.analysis.twin.regions.position_bands import PositionBands
from starforge_tools.analysis.twin.regions.reversal_proximity import ReversalProximity
from starforge_tools.analysis.twin.regions.speed_bands import SpeedBands
from starforge_tools.analysis.twin.regions.stall_detection import StallDetection
from starforge_tools.analysis.twin.regions.voltage_bands import VoltageBands


def default_binnings():
    return (SpeedBands(), PositionBands(), ArmAngleZones(), DirectionSplit(), MotionPhase(), VoltageBands(),
            ReversalProximity(), StallDetection())
