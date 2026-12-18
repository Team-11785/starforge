"""Shim for the old scripts: the reader now lives in starforge_tools.io.wpilog_reader."""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
from starforge_tools.io.wpilog_reader import decode_numbers, numeric_series, read_wpilog

__all__ = ["decode_numbers", "numeric_series", "read_wpilog"]
