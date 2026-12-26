# Onaylı HTML ekran ölçüleri

`geometry.json` is the actual DOM measurement artifact from HayalOS PR validation run 51986543194 (head f38cddcfd8e5a5fb3b2105ca5a55e5eccfdfbeaa). The original six approved HTML files are unchanged; their hashes are in manifest.json. Rectangles are normalized to the 1280 × 720 design canvas. The Android gallery records native Compose semantics rectangles in the same coordinate system. Live TV channels, movies, book covers, apps and connection state are actual user/device content rather than the illustrative prototype fixtures.

## Native visual audit

- Home: six measured topologies, distinct media defaults, theme artwork and radio positions.
- HayPlayer: category/list/video/footer positioning, real video title separate from channel lists, controls restore full-screen playback when hidden.
- HayBook: side and cover grid positions mapped to each reference (5, 4, 5, 5, 6, 5 columns).
- HayCast: six reference action cards and device island; additional real controls remain below the fold.
- Apps: 4-column tiles, 3 columns in Toprak Atölyesi; filters accessible through tools.
- Settings: appearance controls and left/right navigation according to the reference; live settings are not mock switches.

The reference DOM geometry is an audit input, not a statement of pixel-perfect parity. Use actual APK gallery comparisons and explicitly record remaining visual discrepancies.
