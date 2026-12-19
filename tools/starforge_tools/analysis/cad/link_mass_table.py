from starforge_tools.analysis.cad.inertia_math import combined, placed


class LinkMassTable:
    """Mass properties of links in the assembly frame, from each part's own mass properties."""

    def __init__(self, masses):
        self.masses = masses

    def placed_parts(self, link):
        return [placed(self.masses[occurrence.part], occurrence.transform) for occurrence in link.occurrences]

    def of_links(self, links):
        return combined([properties for link in links for properties in self.placed_parts(link)])

    def warnings_for(self, occurrences):
        names = sorted({occurrence.name for occurrence in occurrences if not self.masses[occurrence.part].has_mass})
        return [f"part '{name}' has no mass: set its material (or a mass override) in Onshape" for name in names]
