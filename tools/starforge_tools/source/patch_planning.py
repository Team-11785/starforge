from starforge_tools.source.ambiguous_match import AmbiguousMatch
from starforge_tools.source.java_literals import DEFAULT_SIGNIFICANT_DIGITS, format_java_number
from starforge_tools.source.patch_plan import PatchPlan
from starforge_tools.source.patcher_selection import patcher_for
from starforge_tools.source.source_change import SourceChange


def matches_in_files(source_files, name):
    patcher = patcher_for(name)
    if patcher is None:
        return []
    return [match for source_file in source_files for match in patcher.matches(source_file, name)]


def location_of(match):
    return f"{match.path}:{match.line_number}"


def replaced_text(text, matches_with_literals):
    """Replaces from the end of the file backwards so earlier offsets stay valid."""
    for match, new_literal in sorted(matches_with_literals, key=lambda pair: pair[0].start, reverse=True):
        text = text[: match.start] + new_literal + text[match.end :]
    return text


def patched_texts_of(source_files, replacements):
    by_path = {}
    for match, new_literal in replacements:
        by_path.setdefault(match.path, []).append((match, new_literal))
    texts = {source_file.path: source_file.text for source_file in source_files}
    return {path: replaced_text(texts[path], pairs) for path, pairs in by_path.items()}


def plan_patches(source_files, tuned_values, significant_digits=DEFAULT_SIGNIFICANT_DIGITS):
    """Patches a value only when its name matches exactly one literal across all files."""
    changes, unmatched, ambiguous, replacements = [], [], [], []
    for tuned_value in tuned_values:
        matches = matches_in_files(source_files, tuned_value.name)
        if not matches:
            unmatched.append(tuned_value.name)
            continue
        if len(matches) > 1:
            ambiguous.append(AmbiguousMatch(tuned_value.name, [location_of(match) for match in matches]))
            continue
        match = matches[0]
        new_literal = format_java_number(tuned_value.value, match.literal, significant_digits)
        changes.append(SourceChange(tuned_value.name, match.path, match.line_number, match.literal, new_literal))
        replacements.append((match, new_literal))
    return PatchPlan(changes, unmatched, ambiguous, patched_texts_of(source_files, replacements))
