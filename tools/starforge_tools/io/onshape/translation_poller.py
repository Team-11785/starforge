from starforge_tools.io.onshape.system_clock import SystemClock

DONE = "DONE"
FAILED = "FAILED"
POLL_INTERVAL_S = 1.0
MAX_POLL_INTERVAL_S = 8.0
BACKOFF = 1.5
TIMEOUT_S = 300.0


class TranslationPoller:
    """Waits for an Onshape translation (export) to finish, backing off between polls."""

    def __init__(self, client, clock=None, timeout_s=TIMEOUT_S):
        self.client = client
        self.clock = clock or SystemClock()
        self.timeout_s = timeout_s

    def wait(self, translation):
        deadline = self.clock.now() + self.timeout_s
        interval = POLL_INTERVAL_S
        while translation["requestState"] not in (DONE, FAILED):
            if self.clock.now() + interval > deadline:
                raise TimeoutError(f"Onshape translation {translation['id']} still running after {self.timeout_s:.0f} s")
            self.clock.sleep(interval)
            interval = min(interval * BACKOFF, MAX_POLL_INTERVAL_S)
            translation = self.client.translation(translation["id"])
        if translation["requestState"] == FAILED:
            raise ValueError(f"Onshape translation {translation['id']} failed: {translation.get('failureReason', '')}")
        return translation
