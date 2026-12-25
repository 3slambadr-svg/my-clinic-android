#!/usr/bin/env python3
"""Lane entry point on the probe branch.

The harness calls this file on every lane. On this branch it runs the supplies +
expenses probe instead of the gate walk: same device, same APK, different question.
The gate itself is untouched — gate/drive.py and gate/paths.json are the branch's own
copies, and main's acceptance run is what decides a ship.
"""
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.exit(subprocess.call([sys.executable, os.path.join(HERE, "probe_se.py")]))
