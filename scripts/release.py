import argparse
import os
import subprocess
import sys


def main():
    parser = argparse.ArgumentParser(prog="release.py")
    parser.add_argument("zip_path")
    parser.add_argument("device")
    parser.add_argument("--version", default="1.0")
    parser.add_argument("--romtype", default="UNOFFICIAL")
    parser.add_argument("--maintainer", default="")
    parser.add_argument("--oem", default="")
    parser.add_argument("--device-name", default="")
    args = parser.parse_args()
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    cmd = [
        sys.executable,
        os.path.join(root, "scripts", "ota.py"),
        args.zip_path,
        args.device,
        "--version", args.version,
        "--romtype", args.romtype,
        "--maintainer", args.maintainer,
        "--oem", args.oem,
        "--device-name", args.device_name,
        "--output", os.path.join(root, "ota", args.device + ".json"),
    ]
    result = subprocess.run(cmd)
    if result.returncode != 0:
        return result.returncode
    changelog = os.path.join(root, "ota", "examples", "changelog_" + args.device + ".txt")
    if not os.path.isfile(changelog):
        os.makedirs(os.path.dirname(changelog), exist_ok=True)
        with open(changelog, "w") as handle:
            handle.write("Build type: " + args.romtype + "\n")
            handle.write("Device: " + (args.device_name or args.device) + " (" + args.device + ")\n")
            handle.write("Maintainer: " + args.maintainer + "\n")
            handle.write("Required firmware: see device page\n")
        print(changelog)
    return 0


if __name__ == "__main__":
    sys.exit(main())
