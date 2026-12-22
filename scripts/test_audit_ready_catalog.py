import datetime as dt
import unittest

from audit_ready_catalog import audit, digest, inspect_url


class CatalogAuditTest(unittest.TestCase):
    def setUp(self):
        self.today = dt.date(2026, 12, 23)
        self.url = "https://radio.example.org/live.m3u8"
        self.catalog = {"tv": [], "radio": [{"id": "r1", "name": "Test", "urls": [self.url, self.url, "https://radio.example.org/live?token=secret"]}]}
        self.grant = {"channel_id": "r1", "stream_sha256": digest(self.url), "status": "approved", "publisher": "Test yayıncı", "scopes": ["embedded_playback"], "territories": ["TR"], "evidence_url": "https://radio.example.org/permission", "reviewed_on": "2026-12-22", "expires_on": "2026-12-31"}

    def counts(self, grants):
        return audit(self.catalog, {"schema_version": 1, "grants": grants}, self.today)["sections"]["radio"]["counts"]

    def test_syntax_does_not_imply_license(self):
        counts = self.counts([])
        self.assertEqual(counts["channels"], 1)
        self.assertEqual(counts["eligible_links"], 1)
        self.assertEqual(counts["rejected_links"], 1)
        self.assertEqual(counts["documented_approval_channels"], 0)

    def test_approval_is_channel_and_stream_specific(self):
        self.assertEqual(self.counts([self.grant])["documented_approval_channels"], 1)
        self.assertEqual(self.counts([{**self.grant, "channel_id": "another"}])["documented_approval_channels"], 0)
        self.assertEqual(self.counts([{**self.grant, "stream_sha256": digest("another")}])["documented_approval_channels"], 0)

    def test_expiry_withdrawal_and_region(self):
        for change in ({"expires_on": "2026-12-22"}, {"status": "withdrawn"}, {"territories": ["DE"]}, {"scopes": ["logo"]}, {"evidence_url": ""}):
            with self.subTest(change=change):
                self.assertEqual(self.counts([{**self.grant, **change}])["documented_approval_channels"], 0)

    def test_private_and_temporary_links_rejected(self):
        for url in ("http://127.0.0.1/live", "https://device.internal/live", "https://u:p@radio.example.org/live", "https://radio.example.org/live?%74oken=x"):
            self.assertNotEqual(inspect_url(url), "eligible_syntax")


if __name__ == "__main__":
    unittest.main()
