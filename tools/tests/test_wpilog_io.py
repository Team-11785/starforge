import lzma
import os
import random
import struct
import tempfile
import unittest

from starforge_tools.io.key_selector import KeySelector
from starforge_tools.io.log_series import load_series
from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.wpilog_reader import decode_numbers, read_wpilog
from starforge_tools.io.wpilog_writer import WpilogWriter


class WpilogRoundTripTest(unittest.TestCase):
    def test_written_doubles_read_back_with_times_in_seconds(self):
        writer = WpilogWriter()
        writer.append_doubles("Arm/Volts", [0.0, 0.02, 0.04], [1.0, 2.0, 3.5])
        with tempfile.TemporaryDirectory() as directory:
            path = os.path.join(directory, "roundtrip.wpilog")
            writer.save(path)
            series = load_series(read_wpilog(path), "Arm/Volts")
        self.assertEqual(series.values.tolist(), [1.0, 2.0, 3.5])
        self.assertAlmostEqual(series.times_s[2], 0.04)

    def test_a_compressed_log_reads_the_same(self):
        self.assertEqual(self.read_compressed(lambda data: data), self.plain_log())

    def test_a_compressed_log_cut_off_by_a_power_loss_keeps_its_start(self):
        volts = self.read_compressed(lambda data: data[: len(data) // 2])["Arm/Volts"][1]
        self.assertGreater(len(volts), 0)
        self.assertEqual(volts, self.plain_log()["Arm/Volts"][1][: len(volts)])

    def long_writer(self):
        writer = WpilogWriter()
        noise = random.Random(1)
        times_s = [index * 0.02 for index in range(20000)]
        writer.append_doubles("Arm/Volts", times_s, [noise.random() for _ in times_s])
        return writer

    def plain_log(self):
        with tempfile.TemporaryDirectory() as directory:
            path = os.path.join(directory, "match.wpilog")
            self.long_writer().save(path)
            return read_wpilog(path)

    def read_compressed(self, damage):
        with tempfile.TemporaryDirectory() as directory:
            path = os.path.join(directory, "match.wpilogxz")
            self.long_writer().save(path)
            with open(path, "rb") as plain:
                compressed = lzma.compress(plain.read())
            with open(path, "wb") as log_file:
                log_file.write(damage(compressed))
            return read_wpilog(path)

    def test_missing_key_suggests_close_names(self):
        writer = WpilogWriter()
        writer.append_doubles("Arm/Volts", [0.0], [1.0])
        with tempfile.TemporaryDirectory() as directory:
            path = os.path.join(directory, "missing.wpilog")
            writer.save(path)
            with self.assertRaisesRegex(MissingKeyError, "Arm/Volts"):
                load_series(read_wpilog(path), "Arm/Volt")


class DecodingTest(unittest.TestCase):
    def test_all_double_struct_arrays_are_flattened(self):
        payload = struct.pack("<4d", 1.5, 0.25, -2.0, 3.0)
        self.assertEqual(decode_numbers("struct:SwerveModuleState[]", payload), [1.5, 0.25, -2.0, 3.0])
        self.assertEqual(decode_numbers("struct:SwerveModuleVelocity[]", payload), [1.5, 0.25, -2.0, 3.0])

    def test_rotation2d_is_its_angle(self):
        self.assertEqual(decode_numbers("struct:Rotation2d", struct.pack("<d", 1.25)), [1.25])

    def test_unknown_struct_is_not_numeric(self):
        self.assertIsNone(decode_numbers("struct:Mystery", struct.pack("<d", 1.0)))


class KeySelectorTest(unittest.TestCase):
    def test_index_suffix_is_parsed(self):
        self.assertEqual(KeySelector.parse("/Drive/States[3]"), KeySelector("Drive/States", 3))

    def test_plain_key_uses_first_number(self):
        self.assertEqual(KeySelector.parse("Drive/Volts"), KeySelector("Drive/Volts", 0))


if __name__ == "__main__":
    unittest.main()
