import re

WORDS = re.compile(r"[A-Za-z0-9]+")
RATIO_PREFIX = "ratio_"


def words_of(name):
    return WORDS.findall(name) or ["Mechanism"]


def pascal_case(name):
    text = "".join(word[:1].upper() + word[1:] for word in words_of(name))
    return text if text[0].isalpha() else "Cad" + text


def camel_case(name):
    text = pascal_case(name)
    return text[:1].lower() + text[1:]


def snake_case(name):
    return "_".join(word.lower() for word in words_of(name))


def ratio_variable(mechanism_name):
    """The configuration variable that holds a mechanism's gear reduction: `ratio_<snake name>`."""
    return RATIO_PREFIX + snake_case(mechanism_name)
