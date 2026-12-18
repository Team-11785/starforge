from dataclasses import dataclass

DEFAULT_CHOOSER_KEY = "Auto Choices"
SMART_DASHBOARD_TABLE = "/SmartDashboard/"
SELECTED_SUFFIX = "/selected"


@dataclass(frozen=True)
class ChooserSelection:
    """An option to pick on a dashboard chooser (a SendableChooser or LoggedDashboardChooser)."""

    option: str
    key: str = DEFAULT_CHOOSER_KEY

    @property
    def topic(self) -> str:
        return SMART_DASHBOARD_TABLE + self.key + SELECTED_SUFFIX
