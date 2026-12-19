from starforge_tools.analysis.cad.cad_analysis import CadAnalysis
from starforge_tools.analysis.cad.component_order import component_order
from starforge_tools.analysis.cad.joint_tree_builder import JointTreeBuilder
from starforge_tools.analysis.cad.link_mass_table import LinkMassTable
from starforge_tools.analysis.cad.mechanism_extractor import MechanismExtractor


class CadAnalyzer:
    """Facade: snapshot → joint tree → mechanisms with their numbers → component order."""

    def analyze(self, snapshot):
        builder = JointTreeBuilder(snapshot)
        tree = builder.build()
        link_masses = LinkMassTable(snapshot.masses)
        mechanisms = MechanismExtractor(tree, link_masses, snapshot.variables).mechanisms()
        warnings = (list(snapshot.notes) + builder.warnings + link_masses.warnings_for(snapshot.occurrences))
        return CadAnalysis(snapshot.source, tree, mechanisms, component_order(tree, mechanisms), tuple(warnings))
