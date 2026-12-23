import io
import json
import unittest

from starforge_tools.cli.simcheck.plan_parsing import parse_plan, parse_timeline
from starforge_tools.io.driverstation.ds_mode import DsMode
from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.hal_messages import (
    driver_station_message,
    hal_message,
    joystick_message,
    listed_op_modes,
)
from starforge_tools.io.driverstation.joystick_state import JoystickState
from starforge_tools.io.driverstation.op_mode import NO_OP_MODE_ID, OpMode, op_mode_named
from starforge_tools.io.driverstation.plan_step import PlanStep
from starforge_tools.io.driverstation.scripted_driver_station import ScriptedDriverStation
from starforge_tools.io.driverstation.update_schedule import update_schedule
from starforge_tools.io.driverstation.websocket_frames import TEXT_OPCODE, client_frame, read_frame

PERIOD_S = 0.01
STATION = "blue1"
MESSAGES_PER_UPDATE = 3
AUTO_ID = "72057594037927999"
SCORE_AUTO = OpMode(AUTO_ID, "Score", 1)
AUTO_STEP = PlanStep(1.0, DsMode.AUTO)
TELEOP_STEP = PlanStep(1.0, DsMode.TELEOP)
AUTO_PLAN = DsPlan("auto", (PlanStep(2.0, DsMode.DISABLED), PlanStep(10.0, DsMode.AUTO), PlanStep(1.0, DsMode.DISABLED)))


class FakeClock:
    """A clock that a sleep advances, plus a fixed lateness after every send (a busy machine)."""

    def __init__(self, late_s):
        self.now = 100.0
        self.late_s = late_s
        self.send_times = []
        self.messages = []

    def clock(self):
        return self.now

    def sleep(self, seconds):
        self.now += seconds

    def send(self, message):
        self.messages.append(message)
        if len(self.messages) % MESSAGES_PER_UPDATE == 0:
            self.send_times.append(self.now)
            self.now += self.late_s


def data_of(message):
    return json.loads(message)["data"]


def byte_reader(data):
    return io.BytesIO(data).read


class UpdateScheduleTest(unittest.TestCase):
    def test_updates_are_evenly_spaced_with_no_gap(self):
        offsets = [update.offset_s for update in update_schedule(AUTO_PLAN, PERIOD_S)]
        gaps = {round(b - a, 9) for a, b in zip(offsets, offsets[1:])}
        self.assertEqual(gaps, {PERIOD_S})

    def test_each_step_gets_its_share_of_updates(self):
        modes = [update.step.mode for update in update_schedule(AUTO_PLAN, PERIOD_S)]
        self.assertEqual(len(modes), 1300)
        self.assertEqual(modes.count(DsMode.AUTO), 1000)
        self.assertEqual(modes[200], DsMode.AUTO)
        self.assertEqual(modes[199], DsMode.DISABLED)

    def test_autonomous_is_one_unbroken_run(self):
        modes = [update.step.mode for update in update_schedule(AUTO_PLAN, PERIOD_S)]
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
        self.assertAlmostEqual(fake.send_times[-2] - fake.send_times[0], 12.99, places=6)

    def test_a_late_machine_catches_up_instead_of_drifting(self):
        _, fake = self.play(0.004)
        gaps = [b - a for a, b in zip(fake.send_times[:-1], fake.send_times[1:-1])]
        self.assertLessEqual(max(gaps), PERIOD_S + 1e-9)
        self.assertAlmostEqual(fake.send_times[-2] - fake.send_times[0], 12.99, places=6)

    def test_a_machine_slower_than_the_period_never_sleeps_backwards(self):
        sent, fake = self.play(0.015)
        self.assertEqual(sent, 1300)
        self.assertGreater(fake.send_times[-2] - fake.send_times[0], 12.99)

    def test_the_robot_is_left_disabled(self):
        _, fake = self.play(0.0)
        self.assertFalse(data_of(fake.messages[-1])[">enabled"])

    def test_the_robot_is_left_disabled_when_the_plan_is_interrupted(self):
        fake = FakeClock(0.0)

        def interrupted(_seconds):
            raise KeyboardInterrupt

        station = ScriptedDriverStation(fake.send, period_s=PERIOD_S, clock=fake.clock, sleep=interrupted)
        with self.assertRaises(KeyboardInterrupt):
            station.play(DsPlan("auto", (AUTO_STEP,)))
        self.assertFalse(data_of(fake.messages[-1])[">enabled"])


class HalMessagesTest(unittest.TestCase):
    def test_modes_map_to_robot_mode_and_enabled(self):
        states = [data_of(driver_station_message(PlanStep(1.0, mode), STATION, None)) for mode in DsMode]
        self.assertEqual([(state[">robotMode"], state[">enabled"]) for state in states],
                         [(2, False), (2, True), (1, True), (3, True)])

    def test_the_op_mode_is_only_sent_in_its_own_mode(self):
        self.assertEqual(data_of(driver_station_message(AUTO_STEP, STATION, SCORE_AUTO))[">opMode"], AUTO_ID)
        self.assertEqual(data_of(driver_station_message(TELEOP_STEP, STATION, SCORE_AUTO))[">opMode"], NO_OP_MODE_ID)

    def test_joystick_message_fills_every_axis_and_button(self):
        data = data_of(joystick_message(0, JoystickState({1: -1.0, 2: 0.5}, (1, 10))))
        self.assertEqual(data[">axes"], [0.0, -1.0, 0.5, 0.0, 0.0, 0.0])
        self.assertEqual([index for index, pressed in enumerate(data[">buttons"]) if pressed], [1, 10])

    def test_reads_the_op_modes_the_robot_lists(self):
        text = hal_message("DriverStation", "", {"<opModes": [
            {"id": AUTO_ID, "name": "Score", "group": "", "description": "", "robotMode": 1}]})
        self.assertEqual(listed_op_modes(text), (SCORE_AUTO,))
        self.assertIsNone(listed_op_modes(hal_message("DIO", "1", {"<init": True})))

    def test_an_unknown_op_mode_names_the_listed_ones(self):
        with self.assertRaisesRegex(ValueError, "'Score'"):
            op_mode_named((SCORE_AUTO,), "Scroe")


class WebSocketFramesTest(unittest.TestCase):
    def test_reads_a_short_server_frame(self):
        self.assertEqual(read_frame(byte_reader(b"\x81\x02hi")), (True, TEXT_OPCODE, b"hi"))

    def test_reads_medium_and_long_lengths(self):
        self.assertEqual(read_frame(byte_reader(b"\x81\x7e\x00\xc8" + b"a" * 200))[2], b"a" * 200)
        self.assertEqual(read_frame(byte_reader(b"\x01\x7f" + bytes(6) + b"\x01\x00" + b"b" * 256)),
                         (False, TEXT_OPCODE, b"b" * 256))

    def test_client_frames_are_masked(self):
        frame = client_frame(TEXT_OPCODE, b"Hello", bytes([0x37, 0xFA, 0x21, 0x3D]))
        self.assertEqual(frame, bytes([0x81, 0x85, 0x37, 0xFA, 0x21, 0x3D, 0x7F, 0x9F, 0x4D, 0x51, 0x58]))


class PlanParsingTest(unittest.TestCase):
    def test_parses_steps_joysticks_and_op_mode(self):
        plan = parse_plan("drive", {
            "op_mode": "Example",
            "steps": [{"seconds": 2, "mode": "teleop", "driver": {"left_y": -0.8, "buttons": ["b"]},
                       "operator": {"buttons": ["right_bumper"]}}],
        })
        step = plan.steps[0]
        self.assertEqual(step.mode, DsMode.TELEOP)
        self.assertEqual(step.driver, JoystickState({1: -0.8}, (1,)))
        self.assertEqual(step.operator.buttons, (10,))
        self.assertEqual(plan.op_mode, "Example")

    def test_timeline_is_modes_and_seconds(self):
        plan = parse_timeline("disabled:2,auto:15,disabled:1")
        self.assertEqual([step.mode for step in plan.steps], [DsMode.DISABLED, DsMode.AUTO, DsMode.DISABLED])
        self.assertEqual(plan.total_seconds, 18.0)

    def test_test_mode_is_the_old_name_of_utility(self):
        self.assertEqual(parse_timeline("test:1").steps[0].mode, DsMode.UTILITY)

    def test_unknown_button_is_an_error(self):
        with self.assertRaises(ValueError):
            parse_plan("bad", {"steps": [{"seconds": 1, "mode": "teleop", "driver": {"buttons": ["z"]}}]})
