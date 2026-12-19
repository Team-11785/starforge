from starforge_tools.io.cad.mate_limits import MateLimits
from starforge_tools.io.onshape.quantity_expression import quantity_in_si

LIMITS_ENABLED = "limitsEnabled"
LIMIT_PARAMETERS = {
    "REVOLUTE": ("limitAxialZMin", "limitAxialZMax"),
    "SLIDER": ("limitZMin", "limitZMax"),
}


def parameters_by_id(feature):
    return {parameter.get("parameterId"): parameter for parameter in feature.get("parameters", [])}


def parameter_value(parameter):
    if parameter is None or parameter.get("isNull"):
        return None
    return quantity_in_si(parameter.get("expression", parameter.get("value", "")))


def limits_of(feature, mate_type):
    """A mate feature's limits from `GET .../features`, or None when they are off or unreadable."""
    parameters = parameters_by_id(feature)
    if not parameters.get(LIMITS_ENABLED, {}).get("value") or mate_type not in LIMIT_PARAMETERS:
        return None
    minimum_id, maximum_id = LIMIT_PARAMETERS[mate_type]
    minimum = parameter_value(parameters.get(minimum_id))
    maximum = parameter_value(parameters.get(maximum_id))
    if minimum is None or maximum is None:
        return None
    return MateLimits(minimum, maximum)


def features_by_id(features_response):
    return {feature.get("featureId"): feature for feature in features_response.get("features", [])}
