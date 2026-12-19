from enum import Enum


class MateType(Enum):
    FASTENED = "FASTENED"
    REVOLUTE = "REVOLUTE"
    SLIDER = "SLIDER"
    CYLINDRICAL = "CYLINDRICAL"
    PIN_SLOT = "PIN_SLOT"
    PLANAR = "PLANAR"
    BALL = "BALL"
    PARALLEL = "PARALLEL"
    GROUP = "GROUP"

    @classmethod
    def of(cls, text):
        return cls(text) if text in cls._value2member_map_ else None

    @property
    def is_joint(self):
        return self in (MateType.REVOLUTE, MateType.SLIDER)

    @property
    def is_rigid(self):
        return self in (MateType.FASTENED, MateType.GROUP)
