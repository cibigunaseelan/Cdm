# Cdm product audit

Baseline: `727cdd6785cf2b1100142bcd78a7f79c3e380074`. Scope: Rust engine and CLI, GPUI desktop, Android Compose, browser integration, and release tooling. This is not a production release or a claim of feature parity.

| Area | Findings fixed in this branch | Remaining gate |
| --- | --- | --- |
| HTTP and SQLite | Pause interrupts stalled HTTP headers and transfer bodies. Adaptive throughput history is bounded. Invalid checkpoints no longer replace good state; queue reordering preserves unselected order. | Compare RSS, throughput and pause latency on repeated baseline/candidate runs. |
| Torrents | Validate and add from one immutable metadata snapshot; bound metadata waits and avoid creating output directories on invalid metadata. Rust callers can now preview files. | Wire preview to UI. No pure v2 support or qBittorrent workflow parity claimed. |
| Windows desktop | Selection follows task identity after sorting/filtering. Status and actions are clearer, errors surface, and stale link/media results cannot update a newer draft. | Windows runtime, keyboard navigation, contrast and high-DPI smoke. Full visual redesign not delivered. |
| Android | Up to 50 pasted links/magnets, search and accessible state filters. Torrent imports enforce their 8 MiB limit while reading. | Both APK flavors and real Android lifecycle/SAF tests; no React Native/iOS build. |
| CLI | Up to 100 HTTP(S) links per validated manifest, processed in order. | Failed batches stop; rerun only remaining URLs to avoid duplicating completed files. |
| Browser | Page menu opens the media controls, rule matching merges metadata, and popup handoff rejects changed tabs. No new permissions. | Clean Windows native messaging with installed Chrome/Edge and Firefox. |
| Release tools | Isolated MSI staging; key generation refuses overwrites; build metadata alone does not constitute an upgrade. Verification reports if only the manifest was checked. | Production key ACL/signing and changed-binary MSI upgrade rehearsal. |

- [Competitor matrix and roadmap](feature-matrix.md)
- [Test and release evidence](verification.md)
- [Queue redesign and follow-up audit](queue-redesign.md)
- [Existing threat model](../threat-model.md) and [torrent privacy notice](../torrent-network-privacy.md)
