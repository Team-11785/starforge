import re

from starforge_tools.source.java_literals import (
    JAVA_NUMBER,
    identifier_pattern,
    is_in_line_comment,
    line_number_at,
)
from starforge_tools.source.source_patcher import SourcePatcher
from starforge_tools.source.value_match import ValueMatch

BUILDER_NAME = re.compile(r"^(?P<locator>[A-Za-z_$][\w$.]*)\.(?P<method>[A-Za-z_$][\w$]*)$")
STATEMENT_END = ";"


def method_call_pattern(method):
    return re.compile(rf"\.\s*{re.escape(method)}\s*\(\s*(?P<literal>{JAVA_NUMBER})\s*\)")


def statement_end_after(text, offset):
    end = text.find(STATEMENT_END, offset)
    return len(text) if end < 0 else end


class BuilderCallPatcher(SourcePatcher):
    """`locator.withKP`: the `.withKP(<number>)` call in the statement that starts at the
    identifier `locator`, e.g. `steerGains = new Slot0Configs().withKP(100)`."""

    def handles(self, name):
        return BUILDER_NAME.match(name) is not None

    def matches(self, source_file, name):
        parts = BUILDER_NAME.match(name)
        text = source_file.text
        calls = method_call_pattern(parts["method"])
        found = {}
        for locator in re.finditer(identifier_pattern(parts["locator"]), text):
            if is_in_line_comment(text, locator.start()):
                continue
            statement_end = statement_end_after(text, locator.end())
            for call in calls.finditer(text, locator.end(), statement_end):
                found[call.start("literal")] = ValueMatch(
                    source_file.path, call.start("literal"), call.end("literal"),
                    line_number_at(text, call.start("literal")), call["literal"])
        return list(found.values())
