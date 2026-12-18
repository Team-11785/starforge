from starforge_tools.cli.table_renderer import TableRenderer

COLUMN_GAP = "  "


class PlainTableRenderer(TableRenderer):
    """Aligned columns for a terminal."""

    def render(self, headers, rows):
        table = [list(headers)] + [list(row) for row in rows]
        widths = [max(len(row[column]) for row in table) for column in range(len(headers))]
        lines = [COLUMN_GAP.join(cell.ljust(width) for cell, width in zip(row, widths)).rstrip() for row in table]
        lines.insert(1, COLUMN_GAP.join("-" * width for width in widths))
        return "\n".join(lines)
