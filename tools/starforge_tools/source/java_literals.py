import re

JAVA_NUMBER = r"[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?[dDfF]?"
FLOAT_SUFFIXES = "dDfF"
LINE_COMMENT = "//"
DEFAULT_SIGNIFICANT_DIGITS = 6


def literal_suffix(literal):
    return literal[-1] if literal and literal[-1] in FLOAT_SUFFIXES else ""


def format_java_number(value, original_literal, significant_digits=DEFAULT_SIGNIFICANT_DIGITS):
    """Same suffix as the literal it replaces; always reads as a double (`12.0`, not `12`)."""
    text = f"{value:.{significant_digits}g}"
    if not any(marker in text for marker in ".eEn"):
        text += ".0"
    return text + literal_suffix(original_literal)


def line_number_at(text, offset):
    return text.count("\n", 0, offset) + 1


def is_in_line_comment(text, offset):
    line_start = text.rfind("\n", 0, offset) + 1
    return LINE_COMMENT in text[line_start:offset]


def identifier_pattern(name):
    return rf"(?<![\w$]){re.escape(name)}(?![\w$])"
