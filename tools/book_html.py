"""Renders the whole Book of Starforge into one self-contained HTML file: sidebar, dark mode and
Mermaid diagrams all work offline, so the file can be emailed or attached.

Run from anywhere: .docs-venv/bin/python tools/book_html.py [OUT.html]
Default output: build/Book_of_Starforge.html (build/ is gitignored). Needs the docs requirements
(docs/requirements.txt: Markdown and pymdown-extensions) and the vendored docs/assets/mermaid.min.js.
Each page's heading ids get the page's prefix (`p09-...`), so ids never clash between pages.
"""
import html
import os
import re
import sys

import markdown
from pymdownx.superfences import fence_div_format

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from book_markdown import BOOK_TITLE, DOCS_DIRECTORY, REPO_ROOT, expand_snippets, nav_pages, read_page  # noqa: E402

DEFAULT_OUTPUT = os.path.join(REPO_ROOT, "build", "Book_of_Starforge.html")
MERMAID_SCRIPT = os.path.join(DOCS_DIRECTORY, "assets", "mermaid.min.js")
TITLE_PATTERN = re.compile(r"^#\s+(.+)$", re.M)
ID_PATTERN = re.compile(r'id="([^"]+)"')
LOCAL_HREF_PATTERN = re.compile(r'href="#([^"]+)"')
PAGE_HREF_PATTERN = re.compile(r'href="(?P<page>[\w-]+)\.md(?:#(?P<anchor>[^"]+))?"')
SCRIPT_CLOSE = "</script"
SCRIPT_CLOSE_ESCAPED = "<\\/script"
MARKDOWN_EXTENSIONS = ["tables", "admonition", "attr_list", "toc", "pymdownx.details", "pymdownx.superfences"]
MARKDOWN_CONFIG = {
    "pymdownx.superfences": {
        "custom_fences": [{"name": "mermaid", "class": "mermaid", "format": fence_div_format}],
    },
}

STYLE = """
:root { --bg: #ffffff; --fg: #1f2328; --muted: #59636e; --side: #f6f8fa; --line: #d1d9e0;
        --code: #f3f4f6; --accent: #3f51b5; --note: #e8eaf6; --warn: #fff4e5; }
body.dark { --bg: #161a23; --fg: #e3e6eb; --muted: #9aa4b2; --side: #1d2230; --line: #333a4a;
            --code: #222838; --accent: #8c9eff; --note: #232a45; --warn: #3a2f1c; }
* { box-sizing: border-box; }
body { margin: 0; background: var(--bg); color: var(--fg);
       font: 16px/1.6 -apple-system, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; }
nav { position: fixed; top: 0; bottom: 0; left: 0; width: 280px; overflow-y: auto; padding: 1rem;
      background: var(--side); border-right: 1px solid var(--line); }
nav a { display: block; padding: 2px 0; color: var(--fg); text-decoration: none; font-size: 14px; }
nav a:hover { color: var(--accent); }
nav h2 { font-size: 16px; margin: 0 0 .5rem; }
main { margin-left: 280px; padding: 1rem 3rem 4rem; max-width: 1100px; }
section.page { border-bottom: 1px solid var(--line); padding-bottom: 2rem; }
a { color: var(--accent); }
code, pre { background: var(--code); border-radius: 4px; font-family: ui-monospace, Menlo, Consolas, monospace; }
code { padding: 0 3px; font-size: 90%; }
pre { padding: .75rem; overflow-x: auto; }
pre code { padding: 0; }
table { border-collapse: collapse; margin: 1rem 0; display: block; overflow-x: auto; }
th, td { border: 1px solid var(--line); padding: 4px 8px; text-align: left; vertical-align: top; }
.admonition { border-left: 4px solid var(--accent); background: var(--note); padding: .25rem 1rem; margin: 1rem 0; }
.admonition.warning { border-left-color: #f0a020; background: var(--warn); }
.admonition-title { font-weight: bold; margin: .5rem 0; }
.mermaid { background: var(--bg); text-align: center; }
#theme { position: fixed; top: 10px; right: 16px; padding: 4px 10px; cursor: pointer;
         background: var(--side); color: var(--fg); border: 1px solid var(--line); border-radius: 4px; }
"""

SCRIPT = """
(function () {
  var KEY = "starforge-book-dark";
  var sources = null;
  function saved() { try { return localStorage.getItem(KEY); } catch (blocked) { return null; } }
  function save(value) { try { localStorage.setItem(KEY, value); } catch (blocked) { return; } }
  function isDark() { return document.body.classList.contains("dark"); }
  function draw() {
    var nodes = document.querySelectorAll("div.mermaid");
    if (!window.mermaid || nodes.length === 0) { return; }
    if (sources === null) { sources = Array.prototype.map.call(nodes, function (n) { return n.textContent; }); }
    Array.prototype.forEach.call(nodes, function (n, i) { n.removeAttribute("data-processed"); n.textContent = sources[i]; });
    window.mermaid.initialize({ startOnLoad: false, theme: isDark() ? "dark" : "default" });
    window.mermaid.run({ nodes: nodes }).catch(function () {});
  }
  function setDark(dark) { document.body.classList.toggle("dark", dark); save(dark ? "1" : "0"); draw(); }
  var stored = saved();
  var prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
  document.body.classList.toggle("dark", stored === null ? prefersDark : stored === "1");
  document.getElementById("theme").addEventListener("click", function () { setDark(!isDark()); });
  draw();
})();
"""


def page_prefix(page):
    return "p" + page.split("-", 1)[0].replace(".md", "")


def page_title(page):
    match = TITLE_PATTERN.search(read_page(page))
    return match.group(1).strip() if match else page


def prefixed_ids(body, prefix):
    body = ID_PATTERN.sub(lambda match: f'id="{prefix}-{match.group(1)}"', body)
    return LOCAL_HREF_PATTERN.sub(lambda match: f'href="#{prefix}-{match.group(1)}"', body)


def cross_page_href(match):
    prefix = page_prefix(match.group("page") + ".md")
    anchor = match.group("anchor")
    return f'href="#{prefix}-{anchor}"' if anchor else f'href="#{prefix}"'


def page_html(page):
    body = markdown.markdown(expand_snippets(read_page(page)), extensions=MARKDOWN_EXTENSIONS,
                             extension_configs=MARKDOWN_CONFIG)
    prefix = page_prefix(page)
    body = PAGE_HREF_PATTERN.sub(cross_page_href, prefixed_ids(body, prefix))
    return f'<section class="page" id="{prefix}">\n{body}\n</section>'


def sidebar(pages):
    links = "\n".join(f'<a href="#{page_prefix(page)}">{html.escape(page_title(page))}</a>' for page in pages)
    return f"<nav><h2>{BOOK_TITLE}</h2>\n{links}\n</nav>"


def mermaid_source():
    with open(MERMAID_SCRIPT) as script:
        return script.read().replace(SCRIPT_CLOSE, SCRIPT_CLOSE_ESCAPED)


def document(pages):
    sections = "\n".join(page_html(page) for page in pages)
    return f"""<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{BOOK_TITLE}</title><style>{STYLE}</style></head>
<body>
<button id="theme" type="button">Light / dark</button>
{sidebar(pages)}
<main>
{sections}
</main>
<script>{mermaid_source()}</script>
<script>{SCRIPT}</script>
</body></html>
"""


def main(argv):
    output = argv[0] if argv else DEFAULT_OUTPUT
    os.makedirs(os.path.dirname(os.path.abspath(output)), exist_ok=True)
    with open(output, "w") as book:
        book.write(document(nav_pages()))
    print(f"wrote {output}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
