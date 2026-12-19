from starforge_tools.analysis.cad.rigid_link import RigidLink


class RigidLinkGrouping:
    """Union-find over top-level instances: fastened and group mates, and mates this tool cannot
    turn into joints, join their instances into one rigid link."""

    def __init__(self, occurrences):
        self.occurrences = occurrences
        self.parent = {occurrence.top_instance: occurrence.top_instance for occurrence in occurrences}

    def root(self, instance):
        while self.parent[instance] != instance:
            self.parent[instance] = self.parent[self.parent[instance]]
            instance = self.parent[instance]
        return instance

    def join(self, first_path, second_path):
        first, second = first_path[0], second_path[0]
        if first in self.parent and second in self.parent:
            self.parent[self.root(second)] = self.root(first)

    def join_group(self, paths):
        for path in paths[1:]:
            self.join(paths[0], path)

    def links(self):
        groups = {}
        for occurrence in self.occurrences:
            groups.setdefault(self.root(occurrence.top_instance), []).append(occurrence)
        return tuple(RigidLink(index, tuple(members)) for index, members in enumerate(groups.values()))

    def link_of(self, links, path):
        root = self.root(path[0]) if path and path[0] in self.parent else None
        return next((link for link in links if link.occurrences and self.root(link.occurrences[0].top_instance) == root),
                    None)
