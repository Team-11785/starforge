from dataclasses import dataclass


@dataclass(frozen=True, eq=False)
class JointTree:
    """Links and joints from the base out; `joints` is depth-first, the AdvantageScope order."""

    base: object
    links: tuple
    joints: tuple
    static_links: tuple

    def joint_into(self, link):
        return next((joint for joint in self.joints if joint.child is link), None)

    def children_of(self, link):
        return tuple(joint for joint in self.joints if joint.parent is link)

    def subtree(self, link):
        links = [link]
        for joint in self.children_of(link):
            links.extend(self.subtree(joint.child))
        return links
