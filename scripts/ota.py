import argparse
import hashlib
import json
import os
import sys


def main():
    parser = argparse.ArgumentParser(prog="ota.py")
    parser.add_argument("zip_path")
    parser.add_argument("device")
    parser.add_argument("--version", default="1.0")
    parser.add_argument("--romtype", default="UNOFFICIAL")
    parser.add_argument("--maintainer", default="")
    parser.add_argument("--oem", default="")
    parser.add_argument("--device-name", default="")
    parser.add_argument("--url-base", default="https://github.com/Koshary0/HelioOS/releases/download/v1.0/")
    parser.add_argument("--output", default=None)
    args = parser.parse_args()
    if not os.path.isfile(args.zip_path):
        print("file not found: " + args.zip_path, file=sys.stderr)
        return 1
    digest = hashlib.sha256()
    with open(args.zip_path, "rb") as handle:
        for chunk in iter(lambda: handle.read(1024 * 1024), b""):
            digest.update(chunk)
    filename = os.path.basename(args.zip_path)
    entry = {
        "maintainer": args.maintainer,
        "oem": args.oem,
        "device": args.device_name or args.device,
        "buildtype": args.romtype,
        "datetime": int(os.path.getmtime(args.zip_path)),
        "filename": filename,
        "id": digest.hexdigest(),
        "romtype": args.romtype,
        "size": os.path.getsize(args.zip_path),
        "url": args.url_base.rstrip("/") + "/" + filename,
        "version": args.version,
    }
    output = args.output or os.path.join("ota", args.device + ".json")
    data = {"response": []}
    if os.path.isfile(output):
        with open(output) as handle:
            data = json.load(handle)
    entries = [e for e in data.get("response", []) if e.get("filename") != filename]
    entries.append(entry)
    entries.sort(key=lambda e: e.get("datetime", 0), reverse=True)
    data = {"response": entries}
    os.makedirs(os.path.dirname(output) or ".", exist_ok=True)
    with open(output, "w") as handle:
        json.dump(data, handle, indent=4)
        handle.write("\n")
    print(output)
    return 0


if __name__ == "__main__":
    sys.exit(main())
