import importlib.util
import os
import unittest

TOOLS_DIRECTORY = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CODEMAP_PATH = os.path.join(TOOLS_DIRECTORY, "codemap.py")


def load_codemap():
    spec = importlib.util.spec_from_file_location("codemap", CODEMAP_PATH)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class CodemapTest(unittest.TestCase):
    def test_committed_code_map_is_up_to_date(self):
        codemap = load_codemap()
        self.assertEqual(codemap.committed_page(), codemap.render(),
                         "docs/09-code-map.md is stale: run python3 -I tools/codemap.py")

    def test_every_java_package_has_a_package_info(self):
        self.assertNotIn("(no package-info)", load_codemap().render())
