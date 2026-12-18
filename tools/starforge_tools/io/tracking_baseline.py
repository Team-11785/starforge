import json

MECHANISMS_FIELD = "mechanisms"
MEDIAN_FIELD = "median"


def load_baseline(path):
    """Per mechanism and metric, the all-logs median from an earlier `track --json` file."""
    with open(path) as json_file:
        mechanisms = json.load(json_file)[MECHANISMS_FIELD]
    return {
        mechanism: {metric: summary[MEDIAN_FIELD] for metric, summary in metrics.items()}
        for mechanism, metrics in mechanisms.items()
    }
