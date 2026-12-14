"""Validate a decoded Apple Ad Hoc profile without logging device identifiers."""
import argparse
import datetime as dt
import os
from pathlib import Path
import plistlib
import re


def validate_profile(profile, bundle_id, device_id, now=None):
    if not re.fullmatch(r"(?:[A-Za-z0-9-]+\.){2,}[A-Za-z0-9-]+", bundle_id):
        raise ValueError("Invalid bundle identifier")
    now = now or dt.datetime.now(dt.timezone.utc)
    expiry = profile.get("ExpirationDate")
    if not isinstance(expiry, dt.datetime):
        raise ValueError("Profile expiration is missing")
    if expiry.tzinfo is None:
        expiry = expiry.replace(tzinfo=dt.timezone.utc)
    if expiry <= now:
        raise ValueError("Provisioning profile has expired")
    teams = profile.get("TeamIdentifier", [])
    if len(teams) != 1 or not re.fullmatch(r"[A-Z0-9]{10}", teams[0]):
        raise ValueError("Invalid team identifier")
    uuid = profile.get("UUID", "")
    if not re.fullmatch(r"[A-Fa-f0-9]{8}(?:-[A-Fa-f0-9]{4}){3}-[A-Fa-f0-9]{12}", uuid):
        raise ValueError("Invalid profile UUID")
    entitlements = profile.get("Entitlements", {})
    prefixes = profile.get("ApplicationIdentifierPrefix", [])
    expected_ids = {prefix + "." + bundle_id for prefix in prefixes}
    if entitlements.get("application-identifier") not in expected_ids:
        raise ValueError("Profile does not match the exact app bundle identifier")
    if entitlements.get("com.apple.developer.team-identifier") != teams[0]:
        raise ValueError("Profile team entitlement does not match")
    if entitlements.get("get-task-allow") is not False:
        raise ValueError("Ad Hoc distribution profile required, not development")
    if any(key.startswith("com.apple.developer.carplay") for key in entitlements):
        raise ValueError("This workflow signs the Mobile target only")
    if "iOS" not in profile.get("Platform", []):
        raise ValueError("iOS provisioning profile required")
    devices = profile.get("ProvisionedDevices", [])
    if not device_id or device_id not in devices or profile.get("ProvisionsAllDevices"):
        raise ValueError("Target iPhone must be registered in an Ad Hoc profile")
    if not profile.get("DeveloperCertificates"):
        raise ValueError("Profile has no distribution certificate")
    return {
        "method": "release-testing",
        "signingStyle": "manual",
        "signingCertificate": "Apple Distribution",
        "teamID": teams[0],
        "provisioningProfiles": {bundle_id: uuid},
        "manageAppVersionAndBuildNumber": False,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("profile", type=Path)
    parser.add_argument("export_options", type=Path)
    args = parser.parse_args()
    profile = plistlib.loads(args.profile.read_bytes())
    options = validate_profile(profile, os.environ["IOS_BUNDLE_ID"], os.environ["IOS_TARGET_UDID"])
    args.export_options.write_bytes(plistlib.dumps(options))
    with open(os.environ["GITHUB_ENV"], "a", encoding="utf-8") as output:
        output.write("IOS_TEAM_ID=" + options["teamID"] + "\n")
        output.write("IOS_PROFILE_UUID=" + profile["UUID"] + "\n")
    print("Ad Hoc profile: valid, correct app and registered target device.")


if __name__ == "__main__":
    main()
