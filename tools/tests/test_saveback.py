import unittest

from starforge_tools.source.java_literals import format_java_number
from starforge_tools.source.patch_planning import plan_patches
from starforge_tools.source.source_file import SourceFile
from starforge_tools.source.tuned_value import TunedValue
from starforge_tools.source.tuned_value_naming import apply_naming, constant_name_of
from starforge_tools.source.unified_diff import diff_of
from tests.sample_java import OTHER_JAVA, SAMPLE_JAVA

CONSTANTS_PATH = "DriveConstants.java"
OTHER_PATH = "Other.java"


def plan_for(*tuned_values):
    files = [SourceFile(CONSTANTS_PATH, SAMPLE_JAVA), SourceFile(OTHER_PATH, OTHER_JAVA)]
    return plan_patches(files, list(tuned_values))


class PatchPlanningTest(unittest.TestCase):
    def test_constant_is_replaced_and_suffix_kept(self):
        plan = plan_for(TunedValue("DRIVE_KV", 0.1234567))
        self.assertIn("public static final double DRIVE_KV = 0.123457d;", plan.patched_texts[CONSTANTS_PATH])
        self.assertEqual(plan.changes[0].line_number, 5)

    def test_builder_call_is_replaced(self):
        plan = plan_for(TunedValue("steerGains.withKP", 64.5))
        self.assertIn(".withKP(64.5).withKI(0)", plan.patched_texts[CONSTANTS_PATH])

    def test_diff_shows_only_the_changed_line(self):
        plan = plan_for(TunedValue("STEER_KP", 72.0))
        diff = diff_of(CONSTANTS_PATH, SAMPLE_JAVA, plan.patched_texts[CONSTANTS_PATH])
        removed = [line for line in diff.splitlines() if line.startswith("-") and not line.startswith("---")]
        added = [line for line in diff.splitlines() if line.startswith("+") and not line.startswith("+++")]
        self.assertEqual(removed, ["-  private static final double STEER_KP = 80.0;"])
        self.assertEqual(added, ["+  private static final double STEER_KP = 72.0;"])

    def test_unknown_and_non_literal_names_are_unmatched(self):
        plan = plan_for(TunedValue("NOT_THERE", 1.0), TunedValue("TRACK_WIDTH", 0.6), TunedValue("OLD_KP", 4.0))
        self.assertEqual(plan.unmatched, ["NOT_THERE", "TRACK_WIDTH", "OLD_KP"])
        self.assertEqual(plan.patched_texts, {})

    def test_name_in_two_files_is_ambiguous_and_untouched(self):
        plan = plan_for(TunedValue("DUPLICATED", 3.0))
        self.assertEqual(plan.ambiguous[0].locations, ["DriveConstants.java:9", "Other.java:4"])
        self.assertEqual(plan.patched_texts, {})
        self.assertFalse(plan.is_complete)

    def test_several_changes_in_one_file(self):
        plan = plan_for(TunedValue("DRIVE_KS", 0.2), TunedValue("steerGains.withKS", 0.3))
        text = plan.patched_texts[CONSTANTS_PATH]
        self.assertIn("DRIVE_KS = 0.2;", text)
        self.assertIn(".withKS(0.3);", text)


class NamingTest(unittest.TestCase):
    def test_camel_case_becomes_constant_name(self):
        self.assertEqual(constant_name_of("RateDegreesPerSec"), "RATE_DEGREES_PER_SEC")
        self.assertEqual(constant_name_of("kP"), "K_P")

    def test_rename_by_origin_wins_over_prefix(self):
        values = [TunedValue("kS", 0.1, "fit.json:kS"), TunedValue("kV", 0.2, "fit.json:kV")]
        renamed = apply_naming(values, {"fit.json:kS": "steerGains.withKS"}, "DRIVE_")
        self.assertEqual([value.name for value in renamed], ["steerGains.withKS", "DRIVE_KV"])

    def test_whole_numbers_still_read_as_doubles(self):
        self.assertEqual(format_java_number(12.0, "10"), "12.0")
        self.assertEqual(format_java_number(1e-7, "1.0f"), "1e-07f")


if __name__ == "__main__":
    unittest.main()
