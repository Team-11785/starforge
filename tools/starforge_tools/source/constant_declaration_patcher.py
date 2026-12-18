import re

from starforge_tools.source.java_literals import (
    JAVA_NUMBER,
    identifier_pattern,
    is_in_line_comment,
    line_number_at,
)
from starforge_tools.source.source_patcher import SourcePatcher
from starforge_tools.source.value_match import ValueMatch

IDENTIFIER = re.compile(r"^[A-Za-z_$][\w$]*$")


def declaration_pattern(name):
    return re.compile(
        rf"(?:static\s+final|final\s+static)\s+double\s+{identifier_pattern(name)}\s*=\s*"
        rf"(?P<literal>{JAVA_NUMBER})\s*;"
    )


class ConstantDeclarationPatcher(SourcePatcher):
    """`static final double NAME = <number>;` where the right side is a bare literal."""

    def handles(self, name):
        return IDENTIFIER.match(name) is not None

    def matches(self, source_file, name):
        text = source_file.text
        return [
            ValueMatch(source_file.path, found.start("literal"), found.end("literal"),
                       line_number_at(text, found.start("literal")), found["literal"])
            for found in declaration_pattern(name).finditer(text)
            if not is_in_line_comment(text, found.start())
        ]
