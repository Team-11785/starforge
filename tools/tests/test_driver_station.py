import struct
import unittest

from starforge_tools.cli.simcheck.plan_parsing import parse_plan, parse_timeline
from starforge_tools.io.driverstation.ds_mode import DsMode
from starforge_tools.io.driverstation.ds_packet import ds_packet, joystick_tag
from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.joystick_state import JoystickState
from starforge_tools.io.driverstation.packet_schedule import packet_schedule
from starforge_tools.io.driverstation.plan_step import PlanStep
from starforge_tools.io.driverstation.scripted_driver_station import ScriptedDriverStation

PERIOD_S = 0.01
BLUE_1 = 3
AUTO_PLAN = DsPlan("auto", (PlanStep(2.0, DsMode.DISABLED), PlanStep(10.0, DsMode.AUTO), PlanStep(1.0, DsMode.DISABLED)))


class FakeClock:
    """A clock that a sleep advances, plus a fixed lateness after every send (a busy machine)."""

    def __init__(self, late_s):
        self.now = 100.0
        self.late_s = late_s
        self.send_times = []

    def clock(self):
        return self.now

    def sleep(self, seconds):
        self.now += seconds

    def send(self, packet):
        self.send_times.append(self.now)
        self.now += self.late_s


def control_bytes(packets):
    return [packet[3] for packet in packets]


class PacketScheduleTest(unittest.TestCase):
    def test_packets_are_evenly_spaced_with_no_gap(self):
        offsets = [packet.offset_s for packet in packet_schedule(AUTO_PLAN, PERIOD_S)]
        gaps = {round(b - a, 9) for a, b in zip(offsets, offsets[1:])}
        self.assertEqual(gaps, {PERIOD_S})

    def test_each_step_gets_its_share_of_packets(self):
        modes = [packet.step.mode for packet in packet_schedule(AUTO_PLAN, PERIOD_S)]
        self.assertEqual(len(modes), 1300)
        self.assertEqual(modes.count(DsMode.AUTO), 1000)
        self.assertEqual(modes[200], DsMode.AUTO)
        self.assertEqual(modes[199], DsMode.DISABLED)

    def test_autonomous_is_one_unbroken_run(self):
        modes = [packet.step.mode for packet in packet_schedule(AUTO_PLAN, PERIOD_S)]
        runs = sum(1 for a, b in zip(modes, modes[1:]) if a != DsMode.AUTO and b == DsMode.AUTO)
        self.assertEqual(runs, 1)


class ScriptedDriverStationTest(unittest.TestCase):
    def play(self, late_s):
        fake = FakeClock(late_s)
        station = ScriptedDriverStation(fake.send, period_s=PERIOD_S, clock=fake.clock, sleep=fake.sleep)
        return station.play(AUTO_PLAN), fake

    def test_sends_on_a_fixed_schedule(self):
        sent, fake = self.play(0.0)
        self.assertEqual(sent, 1300)
        self.assertAlmostEqual(fake.send_times[-1] - fake.send_times[0], 12.99, places=6)

    def test_a_late_machine_catches_up_instead_of_drifting(self):
        _, fake = self.play(0.004)
        gaps = [b - a for a, b in zip(fake.send_times, fake.send_times[1:])]
        self.assertLessEqual(max(gaps), PERIOD_S + 1e-9)
        self.assertAlmostEqual(fake.send_times[-1] - fake.send_times[0], 12.99, places=6)

    def test_a_machine_slower_than_the_period_never_sleeps_backwards(self):
        sent, fake = self.play(0.015)
        self.assertEqual(sent, 1300)
        self.assertGreater(fake.send_times[-1] - fake.send_times[0], 12.99)


class DsPacketTest(unittest.TestCase):
    def test_header_has_sequence_version_control_and_station(self):
        packet = ds_packet(0x1234, DsMode.AUTO.control_byte, BLUE_1, ())
        self.assertEqual(struct.unpack(">HBBBB", packet), (0x1234, 0x01, 0x06, 0x00, BLUE_1))

    def test_modes_map_to_driver_station_control_bytes(self):
        packets = [ds_packet(0, mode.control_byte, BLUE_1, ()) for mode in DsMode]
        self.assertEqual(control_bytes(packets), [0x00, 0x04, 0x05, 0x06])

    def test_joystick_tag_scales_axes_and_packs_buttons(self):
        tag = joystick_tag(JoystickState({1: -1.0, 4: 0.5}, (2, 10)))
        self.assertEqual(tag[0], len(tag) - 1)
        self.assertEqual(tag[1:3], bytes([0x0C, 6]))
        self.assertEqual(struct.unpack("6b", tag[3:9]), (0, -127, 0, 0, 64, 0))
        self.assertEqual(tag[9], 10)
        self.assertEqual(int.from_bytes(tag[10:12], "big"), (1 << 1) | (1 << 9))

    def test_sequence_wraps_at_sixteen_bits(self):
        packet = ds_packet(0x10001, DsMode.DISABLED.control_byte, BLUE_1, ())
        self.assertEqual(struct.unpack_from(">H", packet)[0], 1)


class PlanParsingTest(unittest.TestCase):
    def test_parses_steps_joysticks_and_chooser(self):
        plan = parse_plan("drive", {
            "chooser": "Example",
            "steps": [{"seconds": 2, "mode": "teleop", "driver": {"left_y": -0.8, "buttons": ["b"]},
                       "operator": {"buttons": ["right_bumper"]}}],
        })
        step = plan.steps[0]
        self.assertEqual(step.mode, DsMode.TELEOP)
        self.assertEqual(step.driver, JoystickState({1: -0.8}, (2,)))
        self.assertEqual(step.operator.buttons, (6,))
        self.assertEqual(plan.chooser.topic, "/SmartDashboard/Auto Choices/selected")

    def test_timeline_is_modes_and_seconds(self):
        plan = parse_timeline("disabled:2,auto:15,disabled:1")
        self.assertEqual([step.mode for step in plan.steps], [DsMode.DISABLED, DsMode.AUTO, DsMode.DISABLED])
        self.assertEqual(plan.total_seconds, 18.0)

    def test_unknown_button_is_an_error(self):
        with self.assertRaises(ValueError):
            parse_plan("bad", {"steps": [{"seconds": 1, "mode": "teleop", "driver": {"buttons": ["z"]}}]})
