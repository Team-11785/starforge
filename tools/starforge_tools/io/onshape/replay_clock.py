class ReplayClock:
    """A clock where sleeping takes no real time: for replaying saved responses and for tests.
    `slept` lists every requested sleep."""

    def __init__(self):
        self.time_s = 0.0
        self.slept = []

    def now(self):
        return self.time_s

    def sleep(self, seconds):
        self.slept.append(seconds)
        self.time_s += seconds
