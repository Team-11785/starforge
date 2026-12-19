import base64
import hashlib
import hmac
import json
import os
import tempfile
import unittest

import numpy as np

from starforge_tools.io.gltf.glb_composer import GlbComposer
from starforge_tools.io.gltf.glb_file import read_model
from starforge_tools.io.onshape.offline_onshape_api import OfflineOnshapeApi
from starforge_tools.io.onshape.onshape_credentials import OnshapeCredentials
from starforge_tools.io.onshape.onshape_url import OnshapeUrl
from starforge_tools.io.onshape.quantity_expression import quantity_in_si
from starforge_tools.io.onshape.recording_onshape_api import RecordingOnshapeApi
from starforge_tools.io.onshape.replay_clock import ReplayClock
from starforge_tools.io.onshape.request_signer import RequestSigner, string_to_sign
from starforge_tools.io.onshape.translation_poller import TranslationPoller
from tests.onshape_synthetic_robot import FIXTURE_DIRECTORY, json_responses, triangle_glb, write_responses

NONCE = "cg2sDH3k8TSxGqp2gRZjmPkB9"
DATE = "Mon, 11 Apr 2016 20:08:56 GMT"
PATH = "/api/v6/documents"
QUERY = "a=1&b=2"


class ScriptedTranslations:
    def __init__(self, states):
        self.states = list(states)

    def translation(self, translation_id):
        state = self.states.pop(0)
        return {"id": translation_id, "requestState": state, "resultExternalDataIds": ["fid"]}


class RequestSignerTest(unittest.TestCase):
    def setUp(self):
        self.signer = RequestSigner(OnshapeCredentials("ACCESS", "SECRET"), lambda: NONCE, lambda: DATE)

    def test_string_to_sign_is_six_lowercase_lines(self):
        text = string_to_sign("GET", NONCE, DATE, "application/json", PATH, QUERY)
        self.assertEqual(text, f"get\n{NONCE.lower()}\n{DATE.lower()}\napplication/json\n{PATH}\n{QUERY}\n")

    def test_signature_is_base64_hmac_sha256_with_the_secret_key(self):
        message = f"get\n{NONCE}\n{DATE}\napplication/json\n{PATH}\n{QUERY}\n".lower().encode()
        expected = base64.b64encode(hmac.new(b"SECRET", message, hashlib.sha256).digest()).decode()
        headers = self.signer.headers("GET", PATH, QUERY, "application/json")
        self.assertEqual(headers["Authorization"], f"On ACCESS:HmacSHA256:{expected}")
        self.assertEqual((headers["On-Nonce"], headers["Date"]), (NONCE, DATE))

    def test_signature_matches_openssl_hmac(self):
        signature = self.signer.signature("GET", NONCE, DATE, "application/json", PATH, QUERY)
        self.assertEqual(signature, "i1DHtgtaoysLlRonSeF10TWqP7C3YviP4L9KQa5IgRM=")

    def test_credentials_come_from_the_environment_and_stay_hidden(self):
        credentials = OnshapeCredentials.from_environment({"ONSHAPE_ACCESS_KEY": "a", "ONSHAPE_SECRET_KEY": "s"})
        self.assertNotIn("s", repr(credentials).replace("OnshapeCredentials", "").replace("hidden", ""))
        with self.assertRaises(ValueError):
            OnshapeCredentials.from_environment({})


class OnshapeParsingTest(unittest.TestCase):
    def test_url_parses_document_workspace_and_element(self):
        url = OnshapeUrl.parse("https://cad.onshape.com/documents/abc123/w/def456/e/0789ab")
        self.assertEqual((url.document_id, url.wvm, url.wvm_id, url.element_id), ("abc123", "w", "def456", "0789ab"))
        self.assertEqual(url.element_path, "d/abc123/w/def456/e/0789ab")
        with self.assertRaises(ValueError):
            OnshapeUrl.parse("https://cad.onshape.com/documents/abc123")

    def test_quantities_convert_to_si(self):
        self.assertAlmostEqual(quantity_in_si("600 mm"), 0.6)
        self.assertAlmostEqual(quantity_in_si("20 in"), 0.508)
        self.assertAlmostEqual(quantity_in_si("-90 deg"), -np.pi / 2)
        self.assertAlmostEqual(quantity_in_si("1.5 rad"), 1.5)
        self.assertIsNone(quantity_in_si("#travel"))


class TranslationPollerTest(unittest.TestCase):
    def test_polls_with_backoff_until_done(self):
        clock = ReplayClock()
        poller = TranslationPoller(ScriptedTranslations(["ACTIVE", "ACTIVE", "DONE"]), clock)
        done = poller.wait({"id": "t1", "requestState": "ACTIVE"})
        self.assertEqual(done["requestState"], "DONE")
        self.assertEqual(clock.slept, [1.0, 1.5, 2.25])

    def test_gives_up_at_the_timeout(self):
        clock = ReplayClock()
        poller = TranslationPoller(ScriptedTranslations(["ACTIVE"] * 100), clock, timeout_s=10.0)
        with self.assertRaises(TimeoutError):
            poller.wait({"id": "t1", "requestState": "ACTIVE"})
        self.assertLessEqual(clock.now(), 10.0)

    def test_failed_translation_raises(self):
        poller = TranslationPoller(ScriptedTranslations(["FAILED"]), ReplayClock())
        with self.assertRaises(ValueError):
            poller.wait({"id": "t1", "requestState": "ACTIVE"})


class GlbComposerTest(unittest.TestCase):
    def test_shared_part_is_imported_once_and_placed_twice(self):
        composer = GlbComposer()
        part = triangle_glb("Bolt")
        first, second = np.eye(4), np.eye(4)
        second[:3, 3] = [1.0, 2.0, 3.0]
        composer.add_instance(part, first, "Bolt 1")
        composer.add_instance(part, second, "Bolt 2")
        document, binary = read_model(composer.to_bytes())
        self.assertEqual(len(document["meshes"]), 1)
        self.assertEqual(len(binary), 36)
        placed = [node for node in document["nodes"] if node.get("name") == "Bolt 2"][0]
        self.assertEqual(placed["matrix"][12:15], [1.0, 2.0, 3.0])
        self.assertEqual(len(document["scenes"][0]["nodes"]), 2)


class SavedResponsesTest(unittest.TestCase):
    def test_committed_fixtures_match_the_builder(self):
        with tempfile.TemporaryDirectory() as directory:
            write_responses(directory)
            for name in sorted(os.listdir(directory)):
                with open(os.path.join(directory, name), "rb") as built, \
                        open(os.path.join(FIXTURE_DIRECTORY, name), "rb") as committed:
                    if name.endswith(".json"):
                        self.assertEqual(json.load(built), json.load(committed), name)
                    else:
                        self.assertEqual(built.read(), committed.read(), name)

    def test_recorded_responses_replay_offline(self):
        source = OfflineOnshapeApi(FIXTURE_DIRECTORY)
        (method, path, query, _), expected = json_responses()[0]
        with tempfile.TemporaryDirectory() as directory:
            RecordingOnshapeApi(source, directory).get_json(path, query)
            self.assertEqual(OfflineOnshapeApi(directory).get_json(path, query), expected)
            with self.assertRaises(FileNotFoundError):
                OfflineOnshapeApi(directory).get_json("/api/v6/missing")
