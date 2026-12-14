"""Synthetic profile fixtures exercise signing rejection boundaries only."""
import copy
import datetime as dt
import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location("ios_signing", Path(__file__).resolve().parents[1] / "scripts/ios-signing-profile.py")
signing = importlib.util.module_from_spec(spec)
spec.loader.exec_module(signing)


class ProfileTests(unittest.TestCase):
    def setUp(self):
        self.profile = {
            "UUID": "11111111-2222-3333-4444-555555555555",
            "TeamIdentifier": ["TESTTEAM01"],
            "ApplicationIdentifierPrefix": ["TESTTEAM01"],
            "Platform": ["iOS"],
            "ExpirationDate": dt.datetime(2030, 1, 1),
            "ProvisionedDevices": ["SYNTHETIC-DEVICE"],
            "DeveloperCertificates": [b"synthetic-test-fixture"],
            "Entitlements": {
                "application-identifier": "TESTTEAM01.com.example.cartube",
                "com.apple.developer.team-identifier": "TESTTEAM01",
                "get-task-allow": False,
            },
        }

    def validate(self, profile=None, device="SYNTHETIC-DEVICE"):
        return signing.validate_profile(profile or self.profile, "com.example.cartube", device, dt.datetime(2026, 12, 14, tzinfo=dt.timezone.utc))

    def test_registered_device_produces_manual_export(self):
        self.assertEqual(self.validate()["method"], "release-testing")

    def test_unregistered_device_is_rejected(self):
        with self.assertRaises(ValueError):
            self.validate(device="UNREGISTERED-DEVICE")

    def test_invalid_profiles_are_rejected(self):
        mutations = [
            ("ExpirationDate", dt.datetime(2020, 1, 1)),
            ("TeamIdentifier", ["invalid"]),
            ("UUID", "../../invalid"),
            ("Platform", ["tvOS"]),
            ("ProvisionsAllDevices", True),
            ("DeveloperCertificates", []),
        ]
        for key, value in mutations:
            with self.subTest(key=key):
                profile = copy.deepcopy(self.profile)
                profile[key] = value
                with self.assertRaises(ValueError):
                    self.validate(profile)

    def test_wrong_app_and_development_or_carplay_entitlements_are_rejected(self):
        for key, value in [
            ("application-identifier", "TESTTEAM01.*"),
            ("com.apple.developer.team-identifier", "OTHERTEAM1"),
            ("get-task-allow", True),
            ("com.apple.developer.carplay-video", True),
        ]:
            with self.subTest(key=key):
                profile = copy.deepcopy(self.profile)
                profile["Entitlements"][key] = value
                with self.assertRaises(ValueError):
                    self.validate(profile)


if __name__ == "__main__":
    unittest.main()
