import json

from starforge_tools.analysis.cad.cad_analyzer import CadAnalyzer
from starforge_tools.analysis.cad.cad_summary_diff import summary_changes
from starforge_tools.analysis.cad.naming import pascal_case
from starforge_tools.cli.cad.cad_constants_java_renderer import DEFAULT_PACKAGE
from starforge_tools.cli.cad.cad_output_writer import CadOutputWriter
from starforge_tools.cli.cad.cad_report_text import cad_report_text
from starforge_tools.cli.cad.component_layout_text import component_layout_text
from starforge_tools.cli.cad.robot_models import robot_models
from starforge_tools.cli.command import Command
from starforge_tools.io.onshape.cad_fetcher import CadFetcher
from starforge_tools.io.onshape.live_onshape_api import LiveOnshapeApi
from starforge_tools.io.onshape.offline_onshape_api import OfflineOnshapeApi
from starforge_tools.io.onshape.onshape_client import OnshapeClient
from starforge_tools.io.onshape.onshape_credentials import OnshapeCredentials
from starforge_tools.io.onshape.onshape_url import OnshapeUrl
from starforge_tools.io.onshape.part_model_exporter import PartModelExporter
from starforge_tools.io.onshape.recording_onshape_api import RecordingOnshapeApi
from starforge_tools.io.onshape.replay_clock import ReplayClock
from starforge_tools.io.onshape.request_signer import RequestSigner
from starforge_tools.io.onshape.translation_poller import TranslationPoller

DEFAULT_OUT = "cad-out"
NO_CHANGES = "no changes"
CAD_JSON = "cad.json"


def read_summary(path):
    with open(path if path.endswith(".json") else f"{path.rstrip('/')}/{CAD_JSON}", encoding="utf-8") as file:
        return json.load(file)


def onshape_api(args, url):
    if args.offline:
        api = OfflineOnshapeApi(args.offline)
    else:
        api = LiveOnshapeApi(RequestSigner(OnshapeCredentials.from_environment()), url.base_url)
    return RecordingOnshapeApi(api, args.save_responses) if args.save_responses else api


class CadCommand(Command):
    name = "cad"
    help = ("read an Onshape robot assembly: mechanism constants (Java), an AdvantageScope robot model "
            "and a report; --diff compares two runs")

    def configure(self, parser):
        parser.add_argument("url", nargs="?", help="Onshape assembly URL (…/documents/DID/w/WID/e/EID)")
        parser.add_argument("--out", default=DEFAULT_OUT, metavar="DIR", help=f"output folder (default {DEFAULT_OUT})")
        parser.add_argument("--offline", metavar="DIR", help="replay responses saved with --save-responses")
        parser.add_argument("--save-responses", metavar="DIR", help="save every Onshape response for --offline")
        parser.add_argument("--robot-name", metavar="NAME", help="AdvantageScope robot name (default: document name)")
        parser.add_argument("--java-package", default=DEFAULT_PACKAGE, help=f"package (default {DEFAULT_PACKAGE})")
        parser.add_argument("--no-models", action="store_true", help="skip the glTF export (numbers only)")
        parser.add_argument("--diff", nargs=2, metavar=("OLD", "NEW"), help="compare two output folders' cad.json")

    def _diff(self, old, new):
        print("\n".join(summary_changes(read_summary(old), read_summary(new))) or NO_CHANGES)
        return 0

    def _exporter(self, args, client, url):
        clock = ReplayClock() if args.offline else None
        return PartModelExporter(client, url, TranslationPoller(client, clock))

    def run(self, args):
        if args.diff:
            return self._diff(*args.diff)
        if not args.url:
            raise ValueError("give an Onshape assembly URL, or --diff OLD NEW")
        url = OnshapeUrl.parse(args.url)
        client = OnshapeClient(onshape_api(args, url))
        analysis = CadAnalyzer().analyze(CadFetcher(client).fetch(url))
        models = None if args.no_models else robot_models(self._exporter(args, client, url), analysis)
        robot_name = args.robot_name or pascal_case(analysis.source.document_name)
        CadOutputWriter(args.out, robot_name, args.java_package).write(analysis, models)
        print(cad_report_text(analysis))
        print("ComponentPoseLayout for robot code (same order as config.json):")
        print(component_layout_text(analysis.components))
        return 0
