import json
import unittest

from starforge_tools.io.driverstation.msgpack_encoding import pack_array, pack_int, pack_str
from starforge_tools.io.driverstation.nt4_string_publisher import publish_message, value_message
from starforge_tools.io.driverstation.websocket_frames import TEXT_OPCODE, client_frame, masked

MASK = bytes([1, 2, 3, 4])


class MsgpackTest(unittest.TestCase):
    def test_ints_pick_the_smallest_encoding(self):
        self.assertEqual(pack_int(4), b"\x04")
        self.assertEqual(pack_int(200), b"\xcc\xc8")
        self.assertEqual(pack_int(70000), b"\xce\x00\x01\x11\x70")
        self.assertEqual(pack_int(-1), b"\xff")
        self.assertEqual(pack_int(2**40), b"\xcf" + (2**40).to_bytes(8, "big"))

    def test_strings_use_fixstr_then_str8(self):
        self.assertEqual(pack_str("abc"), b"\xa3abc")
        self.assertEqual(pack_str("x" * 40)[:2], b"\xd9\x28")

    def test_nt4_value_message_is_a_four_item_array(self):
        message = value_message("Auto", 5)
        self.assertEqual(message, pack_array([1, 5, 4, "Auto"]))
        self.assertEqual(message[0], 0x94)


class WebSocketFrameTest(unittest.TestCase):
    def test_client_frame_is_final_masked_and_unmasks_back(self):
        payload = publish_message("/SmartDashboard/Auto Choices/selected")
        frame = client_frame(TEXT_OPCODE, payload, MASK)
        self.assertEqual(frame[0], 0x81)
        self.assertEqual(frame[1], 0x80 | 126)
        self.assertEqual(int.from_bytes(frame[2:4], "big"), len(payload))
        self.assertEqual(masked(frame[8:], MASK), payload)
        self.assertEqual(json.loads(payload)[0]["params"]["type"], "string")
