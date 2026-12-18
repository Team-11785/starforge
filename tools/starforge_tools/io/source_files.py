import os

from starforge_tools.source.source_file import SourceFile

JAVA_EXTENSION = ".java"


def java_paths_under(path):
    if not os.path.isdir(path):
        return [path]
    return sorted(
        os.path.join(directory, name)
        for directory, _, names in os.walk(path)
        for name in names
        if name.endswith(JAVA_EXTENSION)
    )


def read_source_files(paths):
    """Reads files, and every .java file under directories."""
    source_files = []
    for path in paths:
        for file_path in java_paths_under(path):
            with open(file_path) as source:
                source_files.append(SourceFile(file_path, source.read()))
    return source_files


def write_texts(texts_by_path):
    for path, text in texts_by_path.items():
        with open(path, "w") as source:
            source.write(text)
