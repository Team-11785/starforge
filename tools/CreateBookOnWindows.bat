
@REM this use wsl to luanch the book in windows
@echo off
wsl bash -c "command -v python3 >/dev/null 2>&1 && python3 -c 'import venv' >/dev/null 2>&1 || (sudo apt-get update && sudo apt-get install -y python3 python3-venv python3-pip); python3 -m venv .docs-venv; .docs-venv/bin/pip install -r docs/requirements.txt; .docs-venv/bin/mkdocs serve; ./docs/build-site.sh; python3 -I tools/book_markdown.py; .docs-venv/bin/python tools/book_html.py"
pause
