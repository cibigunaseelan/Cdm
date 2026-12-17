# Competitor matrix and roadmap

| Reference | Cdm coverage | Major gaps |
| --- | --- | --- |
| [qBittorrent](https://www.qbittorrent.org/index.html) | Basic torrent and magnet support, file selection, limits, and new metadata preview at the Rust layer. | Preview UI, pure v2, tracker/peer workspace, torrent creator, RSS/search automation, and WebUI parity are not established. |
| [IDM](https://internetdownloadmanager.com/features2.html) and its [scheduler](https://www.internetdownloadmanager.com/support/idm-scheduler/idm_scheduler.html) | Segmented/resumable HTTP, Android/CLI bulk entry, scheduling primitives and explicit native browser handoff. | IDM-style automatic interception, site grabber, named and recurring queue UX, and direct comparative benchmarks. |
| [1DM](https://play.google.com/store/apps/details?id=idm.internet.download.manager) | Android browser, foreground jobs, downloads/torrents, playback features and a faster queue workflow. | Tabbed browsing and backup/workflow parity; physical-device restart and background transfer evidence. |
| Platform targets | Existing GPUI on Windows and Android Compose/JNI; private test tooling. | No React Native/iOS app or Linux/macOS desktop distribution claimed. |

## UI work after this branch

- **GPUI:** Prototype a navigation rail, scan-friendly queue and persistent task details. Validate the design on narrow and high-DPI windows, with a keyboard, large result sets and meaningful empty/error states.
- **Android:** Improve queue and browser workflows incrementally. Before replacing Compose, test a typed native task/event contract for stable IDs and reconnection. Migrate list and add-link screens first; keep the service, JNI, SAF, notifications and playback native until physical-device parity is established. Treat iOS as a separate platform with different background-transfer constraints.
- **Torrent:** Let users review names and sizes before adding a job; wire the frozen metadata snapshot to file selection so the confirmed bytes are the bytes used.
