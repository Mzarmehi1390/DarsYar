#!/usr/bin/env bash
set -euo pipefail

avd_home="${ANDROID_AVD_HOME:-$HOME/.android/avd}"
config="$avd_home/darsyar-api35-compact.avd/config.ini"
test -f "$config"

python3 - "$config" <<'PY'
import sys
from pathlib import Path

config = Path(sys.argv[1])
settings = {
    "hw.lcd.width": "864",
    "hw.lcd.height": "1536",
    "hw.lcd.density": "420",
}
lines = config.read_text().splitlines()
for key, value in settings.items():
    prefix = f"{key}="
    replacement = f"{prefix}{value}"
    for index, line in enumerate(lines):
        if line.startswith(prefix):
            lines[index] = replacement
            break
    else:
        lines.append(replacement)
config.write_text(chr(10).join(lines) + chr(10))
print(f"Configured compact AVD display in {config}:")
for key, value in settings.items():
    print(f"{key}={value}")
PY
