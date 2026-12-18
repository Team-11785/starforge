from difflib import unified_diff


def diff_of(path, old_text, new_text):
    relative = path.lstrip("/")
    lines = unified_diff(
        old_text.splitlines(keepends=True),
        new_text.splitlines(keepends=True),
        fromfile=f"a/{relative}",
        tofile=f"b/{relative}",
    )
    return "".join(lines)
