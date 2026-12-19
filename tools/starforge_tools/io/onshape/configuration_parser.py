QUANTITY_PARAMETER = "BTMConfigurationParameterQuantity"


def default_values(response):
    values = {}
    for parameter in response.get("configurationParameters", []):
        if parameter.get("btType", "").startswith(QUANTITY_PARAMETER):
            values[parameter.get("parameterName")] = parameter.get("rangeAndDefault", {}).get("defaultValue")
    return values


def parameter_names(response):
    return {parameter.get("parameterId"): parameter.get("parameterName")
            for parameter in response.get("configurationParameters", [])}


def current_values(response):
    names = parameter_names(response)
    return {names.get(entry.get("parameterId"), entry.get("parameterId")): entry.get("value")
            for entry in response.get("currentConfiguration", []) if isinstance(entry.get("value"), (int, float))}


def configuration_numbers(response):
    """Numeric configuration variables by name: the current value, else the default."""
    values = {name: value for name, value in default_values(response).items() if isinstance(value, (int, float))}
    values.update(current_values(response))
    return {name: float(value) for name, value in values.items()}
