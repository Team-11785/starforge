import json

STDOUT_PATH = "-"
INDENT = 2


def write_json(path, data):
    text = json.dumps(data, indent=INDENT)
    if path == STDOUT_PATH:
        print(text)
        return
    with open(path, "w") as json_file:
        json_file.write(text + "\n")
