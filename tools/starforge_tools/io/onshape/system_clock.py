import time


class SystemClock:
    """Wall-clock time and sleeping; tests pass a fake with the same two methods."""

    def now(self):
        return time.monotonic()

    def sleep(self, seconds):
        time.sleep(seconds)
