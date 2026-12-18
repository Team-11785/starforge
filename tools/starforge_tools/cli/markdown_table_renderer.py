from starforge_tools.cli.table_renderer import TableRenderer


def markdown_row(cells):
    return "| " + " | ".join(cells) + " |"


class MarkdownTableRenderer(TableRenderer):
    def render(self, headers, rows):
        lines = [markdown_row(headers), markdown_row(["---"] * len(headers))]
        lines.extend(markdown_row(row) for row in rows)
        return "\n".join(lines)
