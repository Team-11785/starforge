from starforge_tools.cli.command import Command
from starforge_tools.cli.json_output import write_json
from starforge_tools.io.source_files import read_source_files, write_texts
from starforge_tools.io.tuned_values.fit_json_source import FitJsonSource
from starforge_tools.io.tuned_values.key_value_source import KeyValueSource
from starforge_tools.io.tuned_values.log_tunable_source import DEFAULT_TUNABLE_PREFIX, LogTunableSource
from starforge_tools.source.java_literals import DEFAULT_SIGNIFICANT_DIGITS
from starforge_tools.source.patch_planning import plan_patches
from starforge_tools.source.tuned_value_naming import apply_naming
from starforge_tools.source.unified_diff import diff_of

INCOMPLETE_EXIT = 1
REFUSED_PARTIAL_LINE = "nothing written: some names are unmatched or ambiguous (fix them, or add --allow-partial)"


def parse_renames(texts):
    renames = {}
    for text in texts:
        old, separator, new = text.partition("=")
        if not separator:
            raise ValueError(f"expected OLD=NEW, got '{text}'")
        renames[old] = new
    return renames


def sources_from(args):
    sources = [FitJsonSource(path) for path in args.from_fit]
    sources += [LogTunableSource(path, args.log_prefix) for path in args.from_log]
    if args.set:
        sources.append(KeyValueSource(args.set))
    if not sources:
        raise ValueError("give values with --from-fit, --from-log or --set")
    return sources


def tuned_values_from(args):
    loaded = [value for source in sources_from(args) for value in source.load()]
    return apply_naming(loaded, parse_renames(args.rename), args.name_prefix)


def diff_text(source_files, plan):
    originals = {source_file.path: source_file.text for source_file in source_files}
    return "".join(diff_of(path, originals[path], text) for path, text in plan.patched_texts.items())


def blocks_write(plan, args):
    return args.write and not plan.is_complete and not args.allow_partial


def outcome_line(plan, args):
    if blocks_write(plan, args):
        return REFUSED_PARTIAL_LINE
    return "files written" if args.write else "dry run: nothing written (add --write)"


def summary_lines(plan, args):
    lines = [f"{change.name}: {change.path}:{change.line_number} {change.old_literal} -> {change.new_literal}"
             for change in plan.changes]
    lines += [f"unmatched (not changed): {name}" for name in plan.unmatched]
    lines += [f"ambiguous (not changed): {match.name} at {', '.join(match.locations)}" for match in plan.ambiguous]
    lines.append(outcome_line(plan, args))
    return lines


class SavebackCommand(Command):
    name = "saveback"
    help = "write tuned values back into Java constants and builder calls (dry run unless --write)"

    def configure(self, parser):
        parser.add_argument("paths", nargs="+", help="Java files or directories to search")
        parser.add_argument("--from-fit", action="append", default=[], metavar="JSON", help="`fit --json` output")
        parser.add_argument("--from-log", action="append", default=[], metavar="LOG",
                            help="last values of dashboard tunables in a .wpilog")
        parser.add_argument("--log-prefix", default=DEFAULT_TUNABLE_PREFIX, help="tunable key prefix in the log")
        parser.add_argument("--set", action="append", default=[], metavar="NAME=VALUE")
        parser.add_argument("--rename", action="append", default=[], metavar="OLD=NEW",
                            help="map a value name or log key to a constant NAME or locator.method")
        parser.add_argument("--name-prefix", default="", help="prefix for names not renamed, e.g. DRIVE_")
        parser.add_argument("--digits", type=int, default=DEFAULT_SIGNIFICANT_DIGITS, help="significant digits")
        parser.add_argument("--write", action="store_true", help="actually change the files")
        parser.add_argument("--allow-partial", action="store_true",
                            help="with --write, still write the matched values when other names fail")
        parser.add_argument("--json", metavar="PATH", help="write the plan as JSON ('-' for stdout)")

    def run(self, args):
        source_files = read_source_files(args.paths)
        plan = plan_patches(source_files, tuned_values_from(args), args.digits)
        print(diff_text(source_files, plan), end="")
        if args.write and not blocks_write(plan, args):
            write_texts(plan.patched_texts)
        print("\n".join(summary_lines(plan, args)))
        if args.json:
            write_json(args.json, plan.to_dict())
        return 0 if plan.is_complete else INCOMPLETE_EXIT
