from starforge_tools.source.builder_call_patcher import BuilderCallPatcher
from starforge_tools.source.constant_declaration_patcher import ConstantDeclarationPatcher

DEFAULT_PATCHERS = (ConstantDeclarationPatcher(), BuilderCallPatcher())


def patcher_for(name, patchers=DEFAULT_PATCHERS):
    """The first patcher that understands the name's shape, or None."""
    return next((patcher for patcher in patchers if patcher.handles(name)), None)
