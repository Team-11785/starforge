def base_occurrences(tree):
    return [occurrence for link in (tree.base, *tree.static_links) for occurrence in link.occurrences]


def robot_models(exporter, analysis):
    """(base GLB, one GLB per component) through a `PartModelExporter`."""
    tree = analysis.tree
    base = exporter.group_model(base_occurrences(tree))
    components = [exporter.group_model(component.joint.child.occurrences)
                  for component in analysis.components]
    return base, components
