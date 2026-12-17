# Queue redesign and follow-up audit

Baseline: `c9e2bab9c1ac8f6c4f50f79663e4e03b7da8e47b`. This pass targets the repeated experience of finding, monitoring and retrying downloads, rather than cloning a competitor's interface.

| Area | Now available | Verification |
| --- | --- | --- |
| Windows GPUI | Queue overview with live aggregate speed and counts, clearer navigation and transfer rows, progress bars, and selected-file detail. | 17 Rust view-model tests passed. Native Windows rendering, keyboard/high-DPI layout and installer click-through remain unverified. |
| Android Compose | Tappable overview counts, active/paused/issues views, search and sort, and a clearer add button. Cancelling a video keeps history; finished video rows can open the existing player. | Six focused Kotlin/JUnit tests and pinned ktlint passed. APK builds and physical-device UI remain unverified. |
| HTTP engine | Single-stream transfers report bytes and speed while writing, including when length is unknown; a retry from zero resets reported progress. | Focused known/unknown length and stalled-body tests and strict targeted Clippy passed. |
| CLI | Continue after ordinary failed transfers and retry only selected lines from an unchanged manifest. A user interrupt still stops the batch. | Local HTTP fixture proves the successful first and third files are not requested during a retry of the second. |
| Torrent CLI | Inspect a local v1-compatible torrent and list its files, sizes and hash before downloading. It does not connect to a peer or create a job. | Two offline CLI fixtures passed, including invalid and over-limit input. |
| Browser popup | Clear scan state, searchable media cards, explicit empty states and a settings disclosure. | TypeScript/build, six Bun tests and two Chromium fixture tests passed; installed native handoff not verified. |

## Competitive gaps

- **IDM:** Explicit selective retry now avoids re-downloading completed files. Durable manifest recovery and named recurring queues still need design.
- **qBittorrent:** Richer file, tracker and peer controls and force-recheck/repair are still open.
- **1DM:** Queue search and sorting are now available. User-controlled offline export/import, multi-tab browser workflows, and physical-device restart verification remain open. Android is still Compose; this is not a React Native or iOS release.

No performance multiplier or competitor parity is claimed. The follow-up uses local tests; it does not publish a release or start another CI run.
