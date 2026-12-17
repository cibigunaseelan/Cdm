# Tests, benchmarks and release gates

- **Focused Linux Rust:** 104 HTTP/SQLite tests and 8 torrent tests passed in isolated workstreams using pinned Rust 1.100.0. The 50 GB release-gate case was intentionally ignored. Eight release-tool tests passed, including MSI staging isolation. All five CLI batch tests passed against the integrated engine. A broad integrated run initially hit disk capacity.
- **Extension:** Bun build, TypeScript, six unit tests and two Chromium/Playwright loopback tests passed. Firefox and native messaging were not verified.
- **Android:** Four focused Kotlin/JUnit tests and pinned ktlint passed. APK builds and physical-device flows remain separate checks.
- **GPUI:** Fifteen model tests passed. The exact Linux build cannot validate Windows desktop behavior; the existing tray dependency configuration requires a different Linux feature. Validate on Windows.

Before releasing, install and launch on Windows 11, verify real browser handoff, and confirm an upgrade installs intentionally changed payload hashes. Production signing and app-integrated updates are not verified. On Windows, provision a restricted ACL for the signing-key directory before generating a key. On physical Android devices, verify both flavors, Wi-Fi/metered transitions, SAF, process restart, notification controls and PiP. Run the manual release gate on the candidate SHA; normal CI is not that gate.

The [historical benchmarks](../benchmarks.md) cover earlier local throughput and aria2 comparisons. They are not measurements of this branch. To compare baseline and candidate, use the same machine and lawful loopback fixtures, verify output hashes and report repeated throughput, p50/p95 completion and pause latency, peak RSS and CPU. No measured speedup or competitor advantage is claimed.
