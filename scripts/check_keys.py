import argparse
import os
import sys

KEYS = [
    "releasekey",
    "platform",
    "shared",
    "media",
    "networkstack",
    "verity",
    "otakey",
    "testkey",
    "sdk_sandbox",
    "bluetooth",
    "nfc",
]


def main():
    parser = argparse.ArgumentParser(prog="check_keys.py")
    parser.add_argument("keys_dir")
    args = parser.parse_args()
    missing = []
    for key in KEYS:
        for ext in (".pk8", ".x509.pem"):
            path = os.path.join(args.keys_dir, key + ext)
            if not os.path.isfile(path):
                missing.append(path)
    if missing:
        for path in missing:
            print("missing: " + path)
        return 1
    print("all " + str(len(KEYS)) + " keys present in " + args.keys_dir)
    return 0


if __name__ == "__main__":
    sys.exit(main())
