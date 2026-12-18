from starforge_tools.cli.command import Command
from starforge_tools.cli.number_text import seconds_text
from starforge_tools.cli.plain_table_renderer import PlainTableRenderer
from starforge_tools.io.key_summaries import summarize_numeric_keys
from starforge_tools.io.wpilog_reader import read_wpilog

HEADERS = ("key", "samples", "first s", "last s", "width")
NO_KEYS_MESSAGE = "no numeric keys match"


def row_of(summary):
    return (summary.name, str(summary.sample_count), seconds_text(summary.first_s),
            seconds_text(summary.last_s), str(summary.width))


def keys_text(summaries):
    if not summaries:
        return NO_KEYS_MESSAGE
    return PlainTableRenderer().render(HEADERS, [row_of(summary) for summary in summaries])


class KeysCommand(Command):
    name = "keys"
    help = "list the numeric keys in a log with sample counts and time spans (for --pair, --voltage, ...)"

    def configure(self, parser):
        parser.add_argument("log", help=".wpilog file")
        parser.add_argument("--grep", metavar="PATTERN", help="only keys matching this regular expression "
                                                              "(case-insensitive)")

    def run(self, args):
        print(keys_text(summarize_numeric_keys(read_wpilog(args.log), args.grep)))
        return 0
