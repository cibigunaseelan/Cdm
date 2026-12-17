use std::fs;
use std::process::Command;

fn fixture() -> Vec<u8> {
    // Ordinary synthetic v1 fixture containing a single 7-byte file.
    let mut data =
        b"d4:infod6:lengthi7e4:name11:fixture.bin12:piece lengthi16384e6:pieces20:".to_vec();
    data.extend_from_slice(&[1; 20]);
    data.extend_from_slice(b"ee");
    data
}

#[test]
fn offline_inspection_prints_files_and_hash_without_creating_a_job_or_payload() {
    let dir = tempfile::tempdir().unwrap();
    let path = dir.path().join("input.torrent");
    fs::write(&path, fixture()).unwrap();
    let output = Command::new(env!("CARGO_BIN_EXE_cdm"))
        .current_dir(dir.path())
        .args(["torrent-inspect", "input.torrent"])
        .output()
        .unwrap();
    assert!(output.status.success(), "{:?}", output);
    let stdout = String::from_utf8(output.stdout).unwrap();
    assert!(stdout.contains("Name: \"fixture.bin\""));
    assert!(stdout.contains("[0] 7 bytes \"fixture.bin\""));
    let hash = stdout
        .lines()
        .find_map(|line| line.strip_prefix("Info hash (v1): "))
        .unwrap();
    assert_eq!(hash.len(), 40);
    assert!(hash.bytes().all(|byte| byte.is_ascii_hexdigit()));
    assert_eq!(fs::read_dir(dir.path()).unwrap().count(), 1);
}

#[test]
fn rejects_invalid_or_oversized_local_inputs() {
    let dir = tempfile::tempdir().unwrap();
    let invalid = dir.path().join("invalid.torrent");
    let large = dir.path().join("large.torrent");
    let inconsistent = dir.path().join("inconsistent.torrent");
    fs::write(&invalid, b"not a torrent").unwrap();
    let mut incomplete = fixture();
    let size = incomplete.iter().position(|&byte| byte == b'7').unwrap();
    incomplete.splice(size..=size, b"90000".iter().copied());
    fs::write(&inconsistent, incomplete).unwrap();
    fs::File::create(&large)
        .unwrap()
        .set_len(16 * 1024 * 1024 + 1)
        .unwrap();
    for (path, expected) in [
        ("invalid.torrent", "invalid torrent metainfo"),
        ("large.torrent", "torrent metainfo exceeds 16 MiB"),
        (
            "inconsistent.torrent",
            "invalid torrent file list or piece lengths",
        ),
    ] {
        let output = Command::new(env!("CARGO_BIN_EXE_cdm"))
            .current_dir(dir.path())
            .args(["torrent-inspect", path])
            .output()
            .unwrap();
        assert_eq!(output.status.code(), Some(2));
        assert!(output.stdout.is_empty());
        assert!(String::from_utf8_lossy(&output.stderr).contains(expected));
    }
}
